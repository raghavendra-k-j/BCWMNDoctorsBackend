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


@RestController
@RequestMapping("/verification")
@RequiredArgsConstructor
@Validated
public class VerificationController {

    private final EmailVerificationService emailVerificationService;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final CurrentActorService currentActorService;

    @PostMapping("/email/initiate")
    public ResponseEntity<EmailVerificationInitRes> initEmailVerification(HttpServletRequest servletRequest, @Valid @RequestBody EmailVerificationInitReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        return ResponseEntity.ok(emailVerificationService.initiateVerification(requestMetadata, actor, req));
    }

    @PostMapping("/email/resend-otp")
    public ResponseEntity<EmailOtpResendRes> resendEmailOtp(HttpServletRequest servletRequest, @Valid @RequestBody EmailOtpResendReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        EmailOtpResendRes emailOtpResendRes = emailVerificationService.resendOtp(actor, req);
        return ResponseEntity.ok(emailOtpResendRes);
    }

    @PostMapping("/email/verify-otp")
    public ResponseEntity<EmailOtpVerifyRes> verifyEmailOtp(HttpServletRequest servletRequest, @Valid @RequestBody EmailOtpVerifyReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        EmailOtpVerifyRes emailOtpResendRes = emailVerificationService.verifyOtp(actor, req);
        return ResponseEntity.ok(emailOtpResendRes);
    }

}
