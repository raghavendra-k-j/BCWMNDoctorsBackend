package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.services.MessagingFacilityDataService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;

import java.util.Map;

@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class PatientCreatedEventService {

    private final AccountSetupNotificationService notificationService;
    private final MessagingFacilityDataService messagingFacilityDataService;
    private final AppLinkService appLinkService;

    public void handle(PatientEntity patient, AccountSetupEntity onboardingToken) {
        log.debug("Handling patient created event for Patient ID: {}, Token: {}", patient.getPatientId(), onboardingToken.getToken());

        Long facilityId = patient.getFacilityId();
        Map<String, Object> context = messagingFacilityDataService.getEmailContext(facilityId);
        context.put("user.name", patient.getName());
        context.put("onboarding.link", appLinkService.getOnboardingLink(facilityId, onboardingToken.getToken()));

        notificationService.sendPatientOnboardingNotification(
                facilityId,
                patient.getEmail(),
                patient.getPhone(),
                patient.getWhatsappNo(),
                context
        );
    }
}

