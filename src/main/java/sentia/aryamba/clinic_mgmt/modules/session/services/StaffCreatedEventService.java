package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.services.MessagingFacilityDataService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.util.Map;

@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class StaffCreatedEventService {

    private final AccountSetupNotificationService notificationService;
    private final MessagingFacilityDataService messagingFacilityDataService;
    private final AppLinkService appLinkService;

    public void handle(StaffEntity staff, AccountSetupEntity onboardingToken) {
        log.debug("Handling staff created event for Staff ID: {}, Token: {}", staff.getStaffId(), onboardingToken.getToken());

        Long facilityId = staff.getFacilityId();
        Map<String, Object> context = messagingFacilityDataService.getEmailContext(facilityId);
        context.put("user.name", staff.getFullName());
        context.put("onboarding.link", appLinkService.getOnboardingLink(facilityId, onboardingToken.getToken()));

        notificationService.sendStaffOnboardingNotification(
                facilityId,
                staff.getEmail(),
                staff.getPhone(),
                context
        );
    }
}

