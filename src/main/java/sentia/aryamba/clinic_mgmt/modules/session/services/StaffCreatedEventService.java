package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.services.MessagingFacilityDataService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.util.List;

@Service
@Validated
@Slf4j
@RequiredArgsConstructor
public class StaffCreatedEventService {

    private final OnboardingEmailService onboardingEmailService;
    private final AuthConfigHelper authConfigHelper;
    private final MessagingFacilityDataService messagingFacilityDataService;
    private final AppLinkService appLinkService;

    public void handle(StaffEntity staff, AccountSetupEntity onboardingToken) {
        log.debug("Handling staff created event for Staff ID: {}, Token: {}", onboardingToken.getStaffId(), onboardingToken.getToken());
        Long facilityId = staff.getFacilityId();
        List<Channels> enabledChannels = authConfigHelper.getStaffOnboardingDeliveryChannels(facilityId);

        // Send onboarding email if email channel is enabled and email is present
        if (enabledChannels.contains(Channels.EMAIL) && staff.getEmail() != null && !staff.getEmail().isBlank()) {
            sendEmail(staff, onboardingToken);
        }

        // TODO: Handle other channels - SMS, WhatsApp etc.
    }

    private void sendEmail(StaffEntity staff, AccountSetupEntity onboardingToken) {
        var context = messagingFacilityDataService.getEmailContext(staff.getFacilityId());
        context.put("staff.name", staff.getFullName());
        context.put("onboarding.link", appLinkService.getOnboardingLink(staff.getFacilityId(), onboardingToken.getToken()));
        onboardingEmailService.sendStaffOnboardingEmail(staff.getFacilityId(), staff.getEmail(), context);
    }
}
