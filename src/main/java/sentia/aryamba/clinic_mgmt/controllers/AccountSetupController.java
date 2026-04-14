package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.*;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.AccountSetupBffService;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.services.AccountSetupHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Account Setup")
@RequestMapping("/account-setup")
@Validated
public class AccountSetupController {

    private final AccountSetupBffService accountSetupBffService;
    private final CurrentActorService currentActorService;
    private final AccountSetupHelper accountSetupHelper;
    private final RequestMetaDataHelper requestMetaDataHelper;

    @Operation(summary = "Initiate Account Setup")
    @PostMapping("/init")
    public ResponseEntity<AccountSetupStateRes> initAccountSetup(
            HttpServletRequest request,
            @RequestBody @Valid @NotNull AccountSetupInitReq req
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupStateRes accountSetupStateRes = accountSetupBffService.initAccountSetup(req, requestMetadata);
        return ResponseEntity.ok(accountSetupStateRes);
    }

    @Operation(summary = "Initiate Verification for Account Setup")
    @PostMapping("/verification/init")
    public ResponseEntity<AccountSetupStateRes> initVerification(
            HttpServletRequest request,
            @RequestBody @Valid @NotNull AccountSetupVerificationInitReq req
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupStateRes accountSetupStateRes = accountSetupBffService.initVerification(req, requestMetadata);
        return ResponseEntity.ok(accountSetupStateRes);
    }

    @Operation(summary = "Resend OTP for Account Setup Verification")
    @PostMapping("/verification/resend")
    public ResponseEntity<AccountSetupStateRes> resendVerification(
            HttpServletRequest request,
            @RequestBody @Valid @NotNull AccountSetupVerificationResendReq req
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupStateRes accountSetupStateRes = accountSetupBffService.resendVerification(req, requestMetadata);
        return ResponseEntity.ok(accountSetupStateRes);
    }

    @Operation(summary = "Verify OTP for Account Setup Verification")
    @PostMapping("/verification/verify")
    public ResponseEntity<AccountSetupStateRes> verifyOtp(
            HttpServletRequest request,
            @RequestBody @Valid @NotNull AccountSetupVerificationVerifyReq req
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupStateRes accountSetupStateRes = accountSetupBffService.verifyOtp(req, requestMetadata);
        return ResponseEntity.ok(accountSetupStateRes);
    }

    @Operation(summary = "Skip Verification for Account Setup")
    @PostMapping("/verification/skip")
    public ResponseEntity<AccountSetupStateRes> skipVerification(
            HttpServletRequest request,
            @RequestBody @Valid @NotNull AccountSetupVerificationSkipReq req
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupStateRes accountSetupStateRes = accountSetupBffService.skipVerification(req, requestMetadata);
        return ResponseEntity.ok(accountSetupStateRes);
    }

    @Operation(summary = "Get Current Account Setup State")
    @GetMapping("/{accountSetupId}/state")
    public ResponseEntity<AccountSetupStateRes> getCurrentState(
            HttpServletRequest request,
            @PathVariable @NotNull String accountSetupId
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupStateRes accountSetupStateRes = accountSetupBffService.getCurrentState(accountSetupId, requestMetadata);
        return ResponseEntity.ok(accountSetupStateRes);
    }

    @Operation(summary = "Set Password for Account Setup")
    @PostMapping("/{accountSetupId}/password")
    public ResponseEntity<AccountSetupStateRes> setPassword(
            HttpServletRequest request,
            @PathVariable @NotNull String accountSetupId,
            @RequestBody @Valid @NotNull SetPasswordRequest req
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupStateRes accountSetupStateRes = accountSetupBffService.setPassword(accountSetupId, req, requestMetadata);
        return ResponseEntity.ok(accountSetupStateRes);
    }

    @Operation(summary = "Setup Doctor Profile for Account Setup")
    @PostMapping("/{accountSetupId}/doctor-profile")
    public ResponseEntity<AccountSetupStateRes> setupDoctorProfile(
            HttpServletRequest request,
            @PathVariable @NotNull String accountSetupId,
            @Valid @ModelAttribute DoctorProfileSetupRequest req
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        AccountSetupStateRes accountSetupStateRes = accountSetupBffService.setupDoctorProfile(accountSetupId, req, requestMetadata);
        return ResponseEntity.ok(accountSetupStateRes);
    }

    @Operation(summary = "Get Doctor Profile Prefill Data for Account Setup")
    @GetMapping("/{accountSetupId}/doctor-profile/prefill")
    public ResponseEntity<DoctorProfilePrefillRes> getDoctorProfilePrefill(
            HttpServletRequest request,
            @PathVariable @NotNull String accountSetupId
    ) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(request);
        DoctorProfilePrefillRes prefillRes = accountSetupBffService.getDoctorProfilePrefill(accountSetupId, requestMetadata);
        return ResponseEntity.ok(prefillRes);
    }

}
