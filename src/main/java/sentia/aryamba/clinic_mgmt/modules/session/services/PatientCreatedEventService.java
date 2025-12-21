package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.services.MessagingFacilityDataService;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.sms.SmsSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp.WhatsAppSenderReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;

import java.util.List;

/**
 * Handles sending onboarding link to patients via configured channels.
 */
@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class PatientCreatedEventService {

    private final OnboardingEmailService onboardingEmailService;
    private final AuthConfigHelper authConfigHelper;
    private final MessagingFacilityDataService messagingFacilityDataService;
    private final AppLinkService appLinkService;
    private final SmsSender smsSender;
    private final WhatsAppSender whatsAppSender;

    public void handle(PatientEntity patientEntity, AccountSetupEntity onboardingToken) {
        log.debug("Handling patient created event for Patient ID: {}, Token: {}", onboardingToken.getPatientId(), onboardingToken.getToken());
        Long facilityId = patientEntity.getFacilityId();
        List<Channels> enabledChannels = authConfigHelper.getPatientOnboardingDeliveryChannels(facilityId);

        // Send onboarding email if email channel is enabled and email is present
        if (enabledChannels.contains(Channels.EMAIL) && patientEntity.getEmail() != null && !patientEntity.getEmail().isBlank()) {
            sendEmail(patientEntity, onboardingToken);
        }

        // Send SMS if SMS channel is enabled and phone is present
        if (enabledChannels.contains(Channels.SMS) && patientEntity.getPhone() != null && !patientEntity.getPhone().isBlank()) {
            sendSms(patientEntity, onboardingToken);
        }

        // Send WhatsApp if WhatsApp channel is enabled and phone is present
        if (enabledChannels.contains(Channels.WHATSAPP) && patientEntity.getPhone() != null && !patientEntity.getPhone().isBlank()) {
            sendWhatsApp(patientEntity, onboardingToken);
        }
    }

    private void sendEmail(PatientEntity patientEntity, AccountSetupEntity onboardingToken) {
        var context = messagingFacilityDataService.getEmailContext(patientEntity.getFacilityId());
        context.put("patient.name", patientEntity.getName());
        context.put("onboarding.link", appLinkService.getOnboardingLink(patientEntity.getFacilityId(), onboardingToken.getToken()));
        onboardingEmailService.sendPatientOnboardingEmail(patientEntity.getFacilityId(), patientEntity.getEmail(), context);
    }

    private void sendSms(PatientEntity patientEntity, AccountSetupEntity onboardingToken) {
        try {
            String onboardingLink = appLinkService.getOnboardingLink(patientEntity.getFacilityId(), onboardingToken.getToken());
            String message = "Welcome! Complete your account setup: " + onboardingLink;

            SmsSenderReq req = new SmsSenderReq();
            req.setTo(patientEntity.getPhone());
            req.setMessage(message);
            smsSender.sendSms(req);
            log.info("Sent onboarding SMS to patient: {}", patientEntity.getPatientId());
        } catch (Exception e) {
            log.error("Failed to send onboarding SMS to patient: {}", patientEntity.getPatientId(), e);
        }
    }

    private void sendWhatsApp(PatientEntity patientEntity, AccountSetupEntity onboardingToken) {
        try {
            String onboardingLink = appLinkService.getOnboardingLink(patientEntity.getFacilityId(), onboardingToken.getToken());
            String message = "Welcome! Complete your account setup: " + onboardingLink;

            WhatsAppSenderReq req = new WhatsAppSenderReq();
            req.setTo(patientEntity.getPhone());
            req.setMessage(message);
            whatsAppSender.sendWhatsApp(req);
            log.info("Sent onboarding WhatsApp to patient: {}", patientEntity.getPatientId());
        } catch (Exception e) {
            log.error("Failed to send onboarding WhatsApp to patient: {}", patientEntity.getPatientId(), e);
        }
    }
}
