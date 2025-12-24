package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.UserOnboardingStatus;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.services.IdentityVerificationService;

/**
 * Controller for identity verification during onboarding.
 */
@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Identity Verification", description = "Email and phone verification for onboarding")
@RequestMapping("/identity/verify")
public class IdentityVerificationController {

    private final IdentityVerificationService identityVerificationService;
    private final RequestMetaDataHelper requestMetaDataHelper;

//    @Operation(summary = "Initiate email verification")
//    @PostMapping("/email/initiate")
//    public ResponseEntity<InitiateVerificationRes> initiateEmailVerification(
//            HttpServletRequest request,
//            @Valid @RequestBody InitiateEmailVerificationReq req) {
//        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
//        InitiateVerificationRes res = identityVerificationService.initiateEmailVerification(metadata, req);
//        return ResponseEntity.ok(res);
//    }
//
//    @Operation(summary = "Confirm email verification")
//    @PostMapping("/email/confirm")
//    public ResponseEntity<VerifyCodeRes> confirmEmailVerification(@Valid @RequestBody VerifyIdentityReq req) {
//        VerifyCodeRes res = identityVerificationService.completeEmailVerification(req);
//        return ResponseEntity.ok(res);
//    }
//
//    @Operation(summary = "Initiate phone verification")
//    @PostMapping("/phone/initiate")
//    public ResponseEntity<InitiateVerificationRes> initiatePhoneVerification(
//            HttpServletRequest request,
//            @Valid @RequestBody InitiatePhoneVerificationReq req) {
//        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
//        InitiateVerificationRes res = identityVerificationService.initiatePhoneVerification(metadata, req);
//        return ResponseEntity.ok(res);
//    }
//
//    @Operation(summary = "Confirm phone verification")
//    @PostMapping("/phone/confirm")
//    public ResponseEntity<VerifyCodeRes> confirmPhoneVerification(@Valid @RequestBody VerifyIdentityReq req) {
//        VerifyCodeRes res = identityVerificationService.completePhoneVerification(req);
//        return ResponseEntity.ok(res);
//    }
//
//    @Operation(summary = "Get onboarding status")
//    @GetMapping("/status")
//    public ResponseEntity<UserOnboardingStatus> getOnboardingStatus(
//            @RequestParam Long facilityId,
//            @RequestParam UserType userType,
//            @RequestParam Long userId) {
//        UserOnboardingStatus status = identityVerificationService.getOnboardingStatus(userType, userId, facilityId);
//        return ResponseEntity.ok(status);
//    }
}
