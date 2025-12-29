package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStatus;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.AccountSetupResendService;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.AccountSetupService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Account Setup")
@RequestMapping("/account-setup")
public class AccountSetupController {

    private final AccountSetupService accountSetupService;
    private final AccountSetupResendService accountSetupResendService;
    private final CurrentActorService currentActorService;

    @Operation(summary = "Get Account Setup Status")
    @GetMapping("/status")
    public ResponseEntity<AccountSetupStatus> getTokenDetails(HttpServletRequest servletRequest) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        AccountSetupStatus status = accountSetupService.getAccountSetupStatus(actor);
        return ResponseEntity.ok(status);
    }

    @Operation(summary = "Accept Consent")
    @PostMapping("/accept-consent")
    public ResponseEntity<Void> acceptConsent(HttpServletRequest request) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        accountSetupService.acceptConsent(actor);
        return ResponseEntity.ok().build();
    }


//    @Operation(summary = "Complete Account Setup", description = "Completes the account setup by setting the initial password, accepting terms and conditions, and creating an authenticated session. Returns login credentials with auth token.")
//    @PostMapping("/complete")
//    public ResponseEntity<AccountSetupRes> completeSetup(HttpServletRequest request, @Valid @RequestBody AccountSetupReq req) {
//        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
//        AccountSetupRes response = accountSetupService.completeAccountSetup(metadata, req);
//        return ResponseEntity.ok(response);
//    }
//
//    @Operation(summary = "Get User Onboarding Status", description = "Retrieves the onboarding status for the currently authenticated user, including contact verification status and doctor profile completion (for staff with doctor role).")
//    @GetMapping("/onboarding-status")
//    public ResponseEntity<UserOnboardingStatus> getUserOnboardingStatus(HttpServletRequest request) {
//        CurrentActor actor = currentActorService.actorFromRequest(request);
//        UserOnboardingStatus onboardingStatus = userOnboardingStatusService.getUserOnboardingStatus(actor);
//        return ResponseEntity.ok(onboardingStatus);
//    }

    @Operation(summary = "Resend Account Setup Link to Staff", description = "Admin endpoint to resend account setup notification to a staff member. " + "If no valid token exists or the token is expired, a new token is generated. " + "Previous tokens are invalidated. Fails if account setup is already completed.")
    @PostMapping("/resend/staff/{staffId}")
    public ResponseEntity<Void> resendToStaff(HttpServletRequest request, @PathVariable Long staffId, @RequestParam Long facilityId, @RequestParam(required = false) List<Channels> channels) {
        CurrentActor actor = currentActorService.actorFromRequest(request);
        accountSetupResendService.resendToStaff(facilityId, staffId, channels, actor.getId());
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Resend Account Setup Link to Patient", description = "Admin endpoint to resend account setup notification to a patient. " + "If no valid token exists or the token is expired, a new token is generated. " + "Previous tokens are invalidated. Fails if account setup is already completed.")
    @PostMapping("/resend/patient/{patientId}")
    public ResponseEntity<Void> resendToPatient(HttpServletRequest request, @PathVariable Long patientId, @RequestParam Long facilityId, @RequestParam(required = false) List<Channels> channels) {
        CurrentActor actor = currentActorService.actorFromRequest(request);
        accountSetupResendService.resendToPatient(facilityId, patientId, channels, actor.getId());
        return ResponseEntity.ok().build();
    }

}
