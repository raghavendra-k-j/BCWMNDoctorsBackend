package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.exceptions.PasswordResetException;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.AuthConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.services.VerificationService;

import java.util.Optional;

/**
 * Service for handling password reset flows.
 * <p>
 * Provides a complete password reset workflow:
 * <ol>
 *     <li>Initiate reset - sends OTP to user's email or phone</li>
 *     <li>Resend OTP - resends OTP if needed (with optional channel change)</li>
 *     <li>Verify OTP - validates the code entered by user</li>
 *     <li>Reset password - updates user's password after verification</li>
 * </ol>
 * <p>
 * Supports both staff and patient accounts. Configuration for channels,
 * rate limits, and OTP settings are retrieved from facility-level config.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class PasswordResetService {

    private final VerificationService verificationService;
    private final VerificationRepo verificationRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthConfigHelper authConfigHelper;

    /**
     * Initiates a password reset flow.
     * <p>
     * Looks up the user by email or phone across both staff and patient tables.
     * If found, generates and sends an OTP via the appropriate channel.
     *
     * @param metadata request metadata (IP address, user agent)
     * @param req      initiate reset request
     * @return response with verification ID and masked identifier
     * @throws PasswordResetException if user not found or channel is disabled
     */
    @Transactional
    public InitiateResetRes initiateReset(@Valid RequestMetadata metadata, @Valid InitiateResetReq req) {
        Long facilityId = req.getFacilityId();
        String email = req.getEmail() != null ? req.getEmail().trim() : null;
        String phone = req.getPhone() != null ? req.getPhone().trim() : null;
        IdentifierType identifierType = req.getIdentifierType();

        // 1. Validate user exists
        if (!userExists(facilityId, email, phone)) {
            log.warn("Password reset requested for non-existent user: email={}, phone={} in facility: {}",
                    email, phone, facilityId);
            throw new PasswordResetException(
                    "No account found with this identifier.",
                    PasswordResetException.Reason.USER_NOT_FOUND
            );
        }

        // 2. Determine OTP channel
        OtpChannel channel = determineOtpChannel(facilityId, identifierType, req.getOtpChannel());

        // 3. Validate channel is enabled
        validateChannelEnabled(facilityId, channel);

        // 4. Get configuration values
        int rateLimitWindow = authConfigHelper.getVerificationRateLimitWindowMinutes(facilityId);
        int maxAttempts = authConfigHelper.getVerificationMaxAttempts(facilityId);
        int expiryMinutes = authConfigHelper.getVerificationExpiryMinutes(facilityId);
        int otpLength = authConfigHelper.getVerificationOtpLength(facilityId);

        // 5. Build and send verification request
        InitiateVerificationReq verifyReq = new InitiateVerificationReq();
        verifyReq.setFacilityId(facilityId);
        verifyReq.setEmail(email);
        verifyReq.setPhone(phone);
        verifyReq.setOtpChannel(channel);
        verifyReq.setVerificationIntent(VerificationIntent.PASSWORD_RESET);
        verifyReq.setIpAddress(metadata.getIpAddress());
        verifyReq.setUserAgent(metadata.getUserAgent());
        verifyReq.setRateLimitWindowMinutes(rateLimitWindow);
        verifyReq.setMaxAttempts(maxAttempts);
        verifyReq.setExpiryMinutes(expiryMinutes);
        verifyReq.setOtpLength(otpLength);

        InitiateVerificationRes verifyRes = verificationService.initiateVerification(verifyReq);

        // 6. Build response
        InitiateResetRes response = new InitiateResetRes();
        response.setVerificationId(verifyRes.getVerificationId());
        response.setMaskedIdentifier(maskIdentifier(email, phone, identifierType));
        response.setChannel(channel.name());

        return response;
    }

    /**
     * Resends an OTP for an existing password reset verification.
     * <p>
     * Uses the identifier from the original verification but can optionally
     * use a different delivery channel.
     *
     * @param metadata request metadata (IP address, user agent)
     * @param req      resend OTP request
     * @return response with new verification ID
     * @throws PasswordResetException if verification not found or channel disabled
     */
    @Transactional
    public InitiateResetRes resendOtp(@Valid RequestMetadata metadata, @Valid ResendOtpReq req) {
        Long facilityId = req.getFacilityId();

        // 1. Fetch original verification
        VerificationEntity original = verificationRepo.findByFacilityIdAndVerificationId(
                facilityId, req.getVerificationId()
        ).orElseThrow(() -> new PasswordResetException(
                "Verification session not found.",
                PasswordResetException.Reason.VERIFICATION_NOT_FOUND
        ));

        // 2. Validate intent
        if (original.getVerificationIntent() != VerificationIntent.PASSWORD_RESET) {
            throw new PasswordResetException(
                    "Invalid verification session.",
                    PasswordResetException.Reason.INVALID_VERIFICATION_INTENT
            );
        }

        // 3. Determine channel (use new channel if provided, otherwise keep original)
        OtpChannel channel = req.getNewChannel() != null ? req.getNewChannel() : original.getOtpChannel();
        validateChannelEnabled(facilityId, channel);

        // 4. Get configuration values
        int rateLimitWindow = authConfigHelper.getVerificationRateLimitWindowMinutes(facilityId);
        int maxAttempts = authConfigHelper.getVerificationMaxAttempts(facilityId);
        int expiryMinutes = authConfigHelper.getVerificationExpiryMinutes(facilityId);
        int otpLength = authConfigHelper.getVerificationOtpLength(facilityId);

        // 5. Build and send new verification request (this will invalidate the old one)
        InitiateVerificationReq verifyReq = new InitiateVerificationReq();
        verifyReq.setFacilityId(facilityId);
        verifyReq.setEmail(original.getEmail());
        verifyReq.setPhone(original.getPhone());
        verifyReq.setOtpChannel(channel);
        verifyReq.setVerificationIntent(VerificationIntent.PASSWORD_RESET);
        verifyReq.setIpAddress(metadata.getIpAddress());
        verifyReq.setUserAgent(metadata.getUserAgent());
        verifyReq.setRateLimitWindowMinutes(rateLimitWindow);
        verifyReq.setMaxAttempts(maxAttempts);
        verifyReq.setExpiryMinutes(expiryMinutes);
        verifyReq.setOtpLength(otpLength);

        InitiateVerificationRes verifyRes = verificationService.initiateVerification(verifyReq);

        // 6. Build response
        InitiateResetRes response = new InitiateResetRes();
        response.setVerificationId(verifyRes.getVerificationId());
        response.setMaskedIdentifier(maskIdentifier(original.getEmail(), original.getPhone(), original.getIdentifierType()));
        response.setChannel(channel.name());

        return response;
    }

    /**
     * Verifies the OTP code entered by the user.
     *
     * @param req verify OTP request
     * @return response indicating success
     */
    @Transactional
    public VerifyOtpRes verifyOtp(@Valid VerifyOtpReq req) {
        // Delegate to verification service
        VerifyCodeReq verifyReq = new VerifyCodeReq();
        verifyReq.setFacilityId(req.getFacilityId());
        verifyReq.setVerificationId(req.getVerificationId());
        verifyReq.setCode(req.getCode());
        verifyReq.setMaxAttempts(req.getMaxAttempts());

        VerifyCodeRes verifyRes = verificationService.verify(verifyReq);

        VerifyOtpRes response = new VerifyOtpRes();
        response.setVerificationId(verifyRes.getVerificationId());
        response.setSuccess(verifyRes.getSuccess());
        return response;
    }

    /**
     * Resets the user's password after successful OTP verification.
     *
     * @param req reset password request
     * @throws PasswordResetException if verification invalid or user not found
     */
    @Transactional
    public void resetPassword(@Valid ResetPasswordReq req) {
        Long facilityId = req.getFacilityId();

        // 1. Fetch and validate verification
        VerificationEntity verification = verificationRepo.findByFacilityIdAndVerificationId(
                facilityId, req.getVerificationId()
        ).orElseThrow(() -> new PasswordResetException(
                "Verification session not found.",
                PasswordResetException.Reason.VERIFICATION_NOT_FOUND
        ));

        // 2. Validate verification status
        if (verification.getStatus() != VerificationStatus.VERIFIED) {
            throw new PasswordResetException(
                    "OTP verification not completed.",
                    PasswordResetException.Reason.VERIFICATION_NOT_CONFIRMED
            );
        }

        // 3. Validate intent
        if (verification.getVerificationIntent() != VerificationIntent.PASSWORD_RESET) {
            throw new PasswordResetException(
                    "Invalid verification session.",
                    PasswordResetException.Reason.INVALID_VERIFICATION_INTENT
            );
        }

        // 4. Update password
        String email = verification.getEmail();
        String phone = verification.getPhone();
        String encodedPassword = passwordEncoder.encode(req.getNewPassword());
        boolean updated = updateUserPassword(facilityId, email, phone, encodedPassword);

        if (!updated) {
            log.error("Failed to update password - user not found: email={}, phone={} in facility: {}",
                    email, phone, facilityId);
            throw new PasswordResetException(
                    "Unable to update password. Please contact support.",
                    PasswordResetException.Reason.USER_NOT_FOUND
            );
        }

        // 5. Consume the verification to prevent reuse
        verification.setStatus(VerificationStatus.EXPIRED);
        verificationRepo.save(verification);

        log.info("Password reset successful for user: email={}, phone={} in facility: {}", email, phone, facilityId);
    }

    // =========================================================================
    // Private Helper Methods
    // =========================================================================

    /**
     * Checks if a user exists with the given email or phone in either staff or patient tables.
     */
    private boolean userExists(Long facilityId, String email, String phone) {
        // Check by email
        if (email != null && !email.isEmpty()) {
            if (staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, email).isPresent()) {
                return true;
            }
            if (patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, email).isPresent()) {
                return true;
            }
        }

        // Check by phone
        if (phone != null && !phone.isEmpty()) {
            if (staffRepo.findFirstByFacilityIdAndPhone(facilityId, phone).isPresent()) {
                return true;
            }
            if (patientRepo.findFirstByFacilityIdAndPhone(facilityId, phone).isPresent()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Updates the password for the user with the given email or phone.
     *
     * @return true if password was updated, false if user not found
     */
    private boolean updateUserPassword(Long facilityId, String email, String phone, String encodedPassword) {
        // Try staff first by email
        if (email != null && !email.isEmpty()) {
            Optional<StaffEntity> staffOpt = staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, email);
            if (staffOpt.isPresent()) {
                StaffEntity staff = staffOpt.get();
                staff.setPasswordHash(encodedPassword);
                staffRepo.save(staff);
                return true;
            }

            // Try patient by email
            Optional<PatientEntity> patientOpt = patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, email);
            if (patientOpt.isPresent()) {
                PatientEntity patient = patientOpt.get();
                patient.setPasswordHash(encodedPassword);
                patientRepo.save(patient);
                return true;
            }
        }

        // Try by phone
        if (phone != null && !phone.isEmpty()) {
            Optional<StaffEntity> staffOpt = staffRepo.findFirstByFacilityIdAndPhone(facilityId, phone);
            if (staffOpt.isPresent()) {
                StaffEntity staff = staffOpt.get();
                staff.setPasswordHash(encodedPassword);
                staffRepo.save(staff);
                return true;
            }

            Optional<PatientEntity> patientOpt = patientRepo.findFirstByFacilityIdAndPhone(facilityId, phone);
            if (patientOpt.isPresent()) {
                PatientEntity patient = patientOpt.get();
                patient.setPasswordHash(encodedPassword);
                patientRepo.save(patient);
                return true;
            }
        }

        return false;
    }

    /**
     * Determines the OTP channel based on identifier type and configuration.
     */
    private OtpChannel determineOtpChannel(Long facilityId, IdentifierType type, OtpChannel providedChannel) {
        if (type == IdentifierType.EMAIL) {
            return OtpChannel.EMAIL;
        }

        // For phone, use provided channel or default to SMS
        if (providedChannel != null) {
            return providedChannel;
        }
        return OtpChannel.SMS;
    }

    /**
     * Validates that the specified channel is enabled for password reset.
     */
    private void validateChannelEnabled(Long facilityId, OtpChannel channel) {
        boolean enabled = switch (channel) {
            case EMAIL -> authConfigHelper.getPasswordResetSupportEmail(facilityId);
            case SMS -> authConfigHelper.getPasswordResetSupportSms(facilityId);
            case WHATSAPP -> authConfigHelper.getPasswordResetSupportWhatsapp(facilityId);
        };

        if (!enabled) {
            throw new PasswordResetException(
                    "Password reset via " + channel.name() + " is not available.",
                    PasswordResetException.Reason.CHANNEL_DISABLED
            );
        }
    }

    /**
     * Masks an identifier for display (e.g., "j***@e***le.com" or "****1234").
     */
    private String maskIdentifier(String email, String phone, IdentifierType type) {
        if (type == IdentifierType.EMAIL && email != null) {
            return maskEmail(email);
        } else if (phone != null) {
            return maskPhone(phone);
        }
        return "";
    }

    private String maskEmail(String email) {
        int atIndex = email.indexOf('@');
        if (atIndex <= 1) {
            return "***@" + email.substring(atIndex + 1);
        }

        String localPart = email.substring(0, atIndex);
        String domain = email.substring(atIndex + 1);

        // Mask local part: show first char and last char
        String maskedLocal;
        if (localPart.length() <= 2) {
            maskedLocal = localPart.charAt(0) + "***";
        } else {
            maskedLocal = localPart.charAt(0) + "***" + localPart.charAt(localPart.length() - 1);
        }

        // Mask domain: show first char and TLD
        int dotIndex = domain.lastIndexOf('.');
        String maskedDomain;
        if (dotIndex > 0) {
            maskedDomain = domain.charAt(0) + "***" + domain.substring(dotIndex);
        } else {
            maskedDomain = domain.charAt(0) + "***";
        }

        return maskedLocal + "@" + maskedDomain;
    }

    private String maskPhone(String phone) {
        if (phone.length() <= 4) {
            return "****";
        }
        // Show last 4 digits
        return "****" + phone.substring(phone.length() - 4);
    }
}