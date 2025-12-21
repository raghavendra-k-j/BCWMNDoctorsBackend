package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.*;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.PasswordResetService;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;

/**
 * Controller for password reset operations.
 * <p>
 * Provides endpoints for the complete password reset flow:
 * <ul>
 *     <li>POST /initiate - Start the password reset flow</li>
 *     <li>POST /resend - Resend OTP code</li>
 *     <li>POST /verify-otp - Verify the OTP code</li>
 *     <li>POST /reset - Reset the password</li>
 * </ul>
 */
@RestController
@RequestMapping("/password-reset")
@RequiredArgsConstructor
public class PasswordResetController {

    private final PasswordResetService passwordResetService;
    private final RequestMetaDataHelper requestMetaDataHelper;

    /**
     * Initiates a password reset flow by sending an OTP to the user.
     *
     * @param servletRequest HTTP request for extracting metadata
     * @param req            initiate reset request
     * @return response with verification ID and masked identifier
     */
    @PostMapping("/initiate")
    public ResponseEntity<InitiateResetRes> initiateReset(
            HttpServletRequest servletRequest,
            @RequestBody @Valid InitiateResetReq req) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        InitiateResetRes result = passwordResetService.initiateReset(requestMetadata, req);
        return ResponseEntity.ok(result);
    }

    /**
     * Resends an OTP for an existing password reset verification.
     *
     * @param servletRequest HTTP request for extracting metadata
     * @param req            resend OTP request
     * @return response with new verification ID
     */
    @PostMapping("/resend")
    public ResponseEntity<InitiateResetRes> resendOtp(
            HttpServletRequest servletRequest,
            @RequestBody @Valid ResendOtpReq req) {
        RequestMetadata requestMetadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        InitiateResetRes result = passwordResetService.resendOtp(requestMetadata, req);
        return ResponseEntity.ok(result);
    }

    /**
     * Verifies the OTP code entered by the user.
     *
     * @param req verify OTP request
     * @return response indicating success
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<VerifyOtpRes> verifyOtp(@RequestBody @Valid VerifyOtpReq req) {
        VerifyOtpRes result = passwordResetService.verifyOtp(req);
        return ResponseEntity.ok(result);
    }

    /**
     * Resets the user's password after successful OTP verification.
     *
     * @param req reset password request
     * @return success message
     */
    @PostMapping("/reset")
    public ResponseEntity<Void> resetPassword(@RequestBody @Valid ResetPasswordReq req) {
        passwordResetService.resetPassword(req);
        return ResponseEntity.ok().build();
    }
}
