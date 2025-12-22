package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.AccountSetupService;
import sentia.aryamba.clinic_mgmt.modules.session.services.AuthHelper;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.UserOnboardingStatus;
import sentia.aryamba.clinic_mgmt.modules.verification.services.UserOnboardingStatusService;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Account Setup", description = "Operations related to staff and patient account setup")
@RequestMapping("/account-setup")
public class AccountSetupController {

    private final AccountSetupService accountSetupService;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final UserOnboardingStatusService userOnboardingStatusService;
    private final AuthHelper authHelper;
    private final CurrentActorService currentActorService;

    @Operation(summary = "Get Account Setup Token Details", description = "Retrieves account setup information for a given token, including user type, masked contact details, setup completion status, and token expiration")
    @GetMapping("/tokens/{token}")
    public ResponseEntity<AccountSetupData> getTokenDetails(@PathVariable String token, @RequestParam Long facilityId) {
        AccountSetupToken setupToken = new AccountSetupToken();
        setupToken.setToken(token);
        setupToken.setFacilityId(facilityId);

        AccountSetupData setupData = accountSetupService.getAccountSetupData(setupToken);
        return ResponseEntity.ok(setupData);
    }

    @Operation(summary = "Complete Account Setup", description = "Completes the account setup by setting the initial password, accepting terms and conditions, and creating an authenticated session. Returns login credentials with auth token.")
    @PostMapping("/complete")
    public ResponseEntity<AccountSetupRes> completeSetup(HttpServletRequest request, @Valid @RequestBody AccountSetupReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupRes response = accountSetupService.completeAccountSetup(metadata, req);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Get User Onboarding Status", description = "Retrieves the onboarding status for the currently authenticated user, including contact verification status and doctor profile completion (for staff with doctor role).")
    @GetMapping("/onboarding-status")
    public ResponseEntity<UserOnboardingStatus> getUserOnboardingStatus(HttpServletRequest request) {
        CurrentActor actor = currentActorService.actorFromRequest(request);
        UserOnboardingStatus onboardingStatus = userOnboardingStatusService.getUserOnboardingStatus(actor);
        return ResponseEntity.ok(onboardingStatus);
    }

}

