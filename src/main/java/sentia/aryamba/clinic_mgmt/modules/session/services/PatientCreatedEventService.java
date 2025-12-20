package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.services.MessagingFacilityDataService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;

import java.util.List;

@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class PatientCreatedEventService {

    private final OnboardingEmailService onboardingEmailService;
    private final AuthConfigHelper authConfigHelper;
    private final MessagingFacilityDataService messagingFacilityDataService;
    private final AppLinkService appLinkService;

    public void handle(PatientEntity patientEntity, AccountSetupEntity onboardingToken) {
        log.debug("Handling patient created event for Patient ID: {}, Token: {}", onboardingToken.getPatientId(), onboardingToken.getToken());
        Long facilityId = patientEntity.getFacilityId();
        List<Channels> enabledChannels = authConfigHelper.getPatientOnboardingDeliveryChannels(facilityId);

        // Send onboarding email if email channel is enabled and email is present
        if (enabledChannels.contains(Channels.EMAIL) && patientEntity.getEmail() != null) {
            sendEmail(patientEntity, onboardingToken);
        }

        //TODO: Handle other channels - SMS, WhatsApp etc.
    }

    private void sendEmail(PatientEntity patientEntity, AccountSetupEntity onboardingToken) {
        var context = messagingFacilityDataService.getEmailContext(patientEntity.getFacilityId());
        context.put("patient.name", patientEntity.getName());
        context.put("onboarding.link", appLinkService.getOnboardingLink(patientEntity.getFacilityId(), onboardingToken.getToken()));
        onboardingEmailService.sendPatientOnboardingEmail(patientEntity.getFacilityId(), patientEntity.getEmail(), context);
    }
}
