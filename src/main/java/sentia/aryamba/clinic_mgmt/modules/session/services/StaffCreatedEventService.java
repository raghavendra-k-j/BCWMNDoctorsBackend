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
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.util.List;

/**
 * Handles sending onboarding link to staff via configured channels.
 */
@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class StaffCreatedEventService {

    private final OnboardingEmailService onboardingEmailService;
    private final AuthConfigHelper authConfigHelper;
    private final MessagingFacilityDataService messagingFacilityDataService;
    private final AppLinkService appLinkService;
    private final SmsSender smsSender;
    private final WhatsAppSender whatsAppSender;

    public void handle(StaffEntity staff, AccountSetupEntity onboardingToken) {
        log.debug("Handling staff created event for Staff ID: {}, Token: {}", onboardingToken.getStaffId(), onboardingToken.getToken());
        Long facilityId = staff.getFacilityId();
        List<Channels> enabledChannels = authConfigHelper.getStaffOnboardingDeliveryChannels(facilityId);

        // Send onboarding email if email channel is enabled and email is present
        if (enabledChannels.contains(Channels.EMAIL) && staff.getEmail() != null && !staff.getEmail().isBlank()) {
            sendEmail(staff, onboardingToken);
        }

        // Send SMS if SMS channel is enabled and phone is present
        if (enabledChannels.contains(Channels.SMS) && staff.getPhone() != null && !staff.getPhone().isBlank()) {
            sendSms(staff, onboardingToken);
        }

        // Send WhatsApp if WhatsApp channel is enabled and phone is present
        if (enabledChannels.contains(Channels.WHATSAPP) && staff.getPhone() != null && !staff.getPhone().isBlank()) {
            sendWhatsApp(staff, onboardingToken);
        }
    }

    private void sendEmail(StaffEntity staff, AccountSetupEntity onboardingToken) {
        var context = messagingFacilityDataService.getEmailContext(staff.getFacilityId());
        context.put("staff.name", staff.getFullName());
        context.put("onboarding.link", appLinkService.getOnboardingLink(staff.getFacilityId(), onboardingToken.getToken()));
        onboardingEmailService.sendStaffOnboardingEmail(staff.getFacilityId(), staff.getEmail(), context);
    }

    private void sendSms(StaffEntity staff, AccountSetupEntity onboardingToken) {
        try {
            String onboardingLink = appLinkService.getOnboardingLink(staff.getFacilityId(), onboardingToken.getToken());
            String message = "Welcome! Complete your account setup: " + onboardingLink;

            SmsSenderReq req = new SmsSenderReq();
            req.setTo(staff.getPhone());
            req.setMessage(message);
            smsSender.sendSms(req);
            log.info("Sent onboarding SMS to staff: {}", staff.getStaffId());
        } catch (Exception e) {
            log.error("Failed to send onboarding SMS to staff: {}", staff.getStaffId(), e);
        }
    }

    private void sendWhatsApp(StaffEntity staff, AccountSetupEntity onboardingToken) {
        try {
            String onboardingLink = appLinkService.getOnboardingLink(staff.getFacilityId(), onboardingToken.getToken());
            String message = "Welcome! Complete your account setup: " + onboardingLink;

            WhatsAppSenderReq req = new WhatsAppSenderReq();
            req.setTo(staff.getPhone());
            req.setMessage(message);
            whatsAppSender.sendWhatsApp(req);
            log.info("Sent onboarding WhatsApp to staff: {}", staff.getStaffId());
        } catch (Exception e) {
            log.error("Failed to send onboarding WhatsApp to staff: {}", staff.getStaffId(), e);
        }
    }
}
