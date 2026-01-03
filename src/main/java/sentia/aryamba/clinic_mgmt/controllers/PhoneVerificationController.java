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
import sentia.aryamba.clinic_mgmt.modules.verification.services.PhoneVerificationService;


/**
 * REST controller for phone verification endpoints.
 * Handles OTP initiation (via SMS/WhatsApp), resend with optional channel change, and verification.
 */
@RestController
@RequestMapping("/verification")
@RequiredArgsConstructor
@Validated
public class PhoneVerificationController {

    private final PhoneVerificationService phoneVerificationService;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final CurrentActorService currentActorService;

    /** Initiates phone verification process by sending OTP via SMS or WhatsApp. */
    @PostMapping("/phone/initiate")
    public ResponseEntity<PhoneVerificationInitRes> initPhoneVerification(HttpServletRequest servletRequest, @Valid @RequestBody PhoneVerificationInitReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        return ResponseEntity.ok(phoneVerificationService.initiateVerification(requestMetadata, actor, req));
    }

    /** Resends OTP for an existing phone verification session. Optionally changes delivery channel. */
    @PostMapping("/phone/resend-otp")
    public ResponseEntity<PhoneOtpResendRes> resendPhoneOtp(HttpServletRequest servletRequest, @Valid @RequestBody PhoneOtpResendReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        return ResponseEntity.ok(phoneVerificationService.resendOtp(actor, req));
    }

    /** Verifies the OTP entered by the user. */
    @PostMapping("/phone/verify-otp")
    public ResponseEntity<PhoneOtpVerifyRes> verifyPhoneOtp(HttpServletRequest servletRequest, @Valid @RequestBody PhoneOtpVerifyReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        return ResponseEntity.ok(phoneVerificationService.verifyOtp(actor, req));
    }

}
