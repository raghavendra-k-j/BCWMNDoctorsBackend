package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupPolicy;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStatus;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.AccountSetupHelper;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.AccountSetupService;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.ConsentAcceptanceService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Account Setup")
@RequestMapping("/account-setup")
public class AccountSetupController {

    private final ConsentAcceptanceService consentAcceptanceService;
    private final AccountSetupService accountSetupService;
    private final CurrentActorService currentActorService;
    private final AccountSetupHelper accountSetupHelper;
    private final RequestMetaDataHelper requestMetaDataHelper;

    @Operation(summary = "Account Setup Policy")
    @GetMapping("/policy")
    public ResponseEntity<AccountSetupPolicy> accountSetupPolicy(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        AccountSetupPolicy accountSetupPolicy = accountSetupService.getAccountSetupPolicy(actor);
        return ResponseEntity.ok(accountSetupPolicy);
    }

    @Operation(summary = "Account Setup Status")
    @GetMapping("/status")
    public ResponseEntity<AccountSetupStatus> accountSetupStatus(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        AccountSetupStatus accountSetupStatus = accountSetupService.getAccountSetupStatus(actor);
        return ResponseEntity.ok(accountSetupStatus);
    }

    @Operation(summary = "Refresh Account Setup Status")
    @PostMapping("/status/refresh")
    public ResponseEntity<AccountSetupStatus> refreshAccountSetupStatus(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        AccountSetupStatus status = accountSetupService.refreshAccountSetupStatus(actor);
        return ResponseEntity.ok(status);
    }

    @Operation(summary = "Accept Consent")
    @PostMapping("/accept-consent")
    public ResponseEntity<Void> acceptConsent(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        consentAcceptanceService.acceptConsent(actor, requestMetadata);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Skip Email Verification for the logged in user")
    @PostMapping("/skip-email-verification")
    public ResponseEntity<Void> skipEmailVerification(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        accountSetupService.skipEmailVerification(actor);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Skip Phone Verification for the logged in user")
    @PostMapping("/skip-phone-verification")
    public ResponseEntity<Void> skipPhoneVerification(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        accountSetupService.skipPhoneVerification(actor);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Skip Doctor Profile Setup for the logged in user")
    @PostMapping("/skip-doctor-profile-setup")
    public ResponseEntity<Void> skipDoctorProfileSetup(HttpServletRequest request) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        accountSetupService.skipDoctorProfileSetup(actor);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Reset Account Setup for the logged in user (for testing purposes only)")
    @PostMapping("/reset")
    public void resetAccountSetup(HttpServletRequest servletRequest) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        accountSetupHelper.resetAccountSetup(actor);
    }

}
