package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.services.VerificationService;

/**
 * Controller for email and phone verification operations.
 * <p>
 * Provides endpoints for the complete verification flow:
 * <ul>
 *     <li>POST /initiate - Start email or phone verification</li>
 *     <li>POST /resend - Resend OTP code</li>
 *     <li>POST /verify-otp - Verify the OTP code</li>
 * </ul>
 */
@RestController
@RequestMapping("/verification")
@RequiredArgsConstructor
public class VerificationController {

    private final VerificationService verificationService;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final CurrentActorService currentActorService;


    /**
     * Gets the phone verification configuration for the current actor.
     */
    @Operation(summary = "Get Phone Verification Configuration")
    @GetMapping("/phone-verification-config")
    public ResponseEntity<PhoneVerificationConfig> getPhoneVerificationConfig(HttpServletRequest servletRequest) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        PhoneVerificationConfig config = verificationService.getPhoneVerificationConfig(actor);
        return ResponseEntity.ok(config);
    }


    /**
     * Gets the email verification configuration for the current actor.
     */
    @Operation(summary = "Get Email Verification Configuration")
    @GetMapping("/email-verification-config")
    public ResponseEntity<EmailVerificationConfig> getEmailVerificationConfig(HttpServletRequest servletRequest) {
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        EmailVerificationConfig config = verificationService.getEmailVerificationConfig(actor);
        return ResponseEntity.ok(config);
    }

    /**
     * Initiates an email or phone verification by sending an OTP to the user.
     *
     * @param servletRequest HTTP request for extracting metadata
     * @param req            initiate verification request
     * @return response with verification ID and masked identifier
     */
    @PostMapping("/initiate")
    public ResponseEntity<InitiateVerificationRes> initiateVerification(HttpServletRequest servletRequest, @RequestBody @Valid InitiateVerificationReq req) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        CurrentActor actor = currentActorService.requireActorFromRequest(servletRequest);
        InitiateVerificationRes result = verificationService.initiateVerification(actor, requestMetadata, req);
        return ResponseEntity.ok(result);
    }

    /**
     * Resends an OTP for an existing verification.
     *
     * @param servletRequest HTTP request for extracting metadata
     * @param req            resend OTP request
     * @return response with new verification ID
     */
    @PostMapping("/resend")
    public ResponseEntity<InitiateVerificationRes> resendOtp(
            HttpServletRequest servletRequest,
            @RequestBody @Valid ResendVerificationOtpReq req) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        InitiateVerificationRes result = verificationService.resendOtp(requestMetadata, req);
        return ResponseEntity.ok(result);
    }

    /**
     * Verifies the OTP code entered by the user.
     *
     * @param req verify OTP request
     * @return response with verification ID on success
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<VerifyOtpRes> verifyOtp(@RequestBody @Valid VerifyOtpReq req) {
        VerifyOtpRes result = verificationService.verifyOtp(req);
        return ResponseEntity.ok(result);
    }
}
