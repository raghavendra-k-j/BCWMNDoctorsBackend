package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.services.EmailVerificationService;


/**
 * REST controller for email verification endpoints.
 * Handles OTP initiation, resend, and verification.
 */
@RestController
@RequestMapping("/verification")
@RequiredArgsConstructor
@Validated
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final CurrentActorService currentActorService;

    /** Initiates email verification process by sending OTP. */
    @PostMapping("/email/initiate")
    public ResponseEntity<EmailVerificationInitRes> initEmailVerification(HttpServletRequest servletRequest, @Valid @RequestBody EmailVerificationInitReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        return ResponseEntity.ok(emailVerificationService.initiateVerification(requestMetadata, actor, req));
    }

    /** Resends OTP for an existing email verification session. */
    @PostMapping("/email/resend-otp")
    public ResponseEntity<EmailOtpResendRes> resendEmailOtp(HttpServletRequest servletRequest, @Valid @RequestBody EmailOtpResendReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        return ResponseEntity.ok(emailVerificationService.resendOtp(actor, req));
    }

    /** Verifies the OTP entered by the user. */
    @PostMapping("/email/verify-otp")
    public ResponseEntity<EmailOtpVerifyRes> verifyEmailOtp(HttpServletRequest servletRequest, @Valid @RequestBody EmailOtpVerifyReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        return ResponseEntity.ok(emailVerificationService.verifyOtp(actor, req));
    }

}
