package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.entities.PasswordResetEntity;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.exceptions.PasswordResetException;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.*;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.repo.PasswordResetRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.verification.models.RateLimitConfig;
import sentia.aryamba.clinic_mgmt.modules.verification.services.OtpService;
import sentia.aryamba.clinic_mgmt.modules.verification.services.RateLimitService;

import java.time.LocalDateTime;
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
 * Supports both staff and patient accounts. Uses shared OtpService and RateLimitService
 * for OTP generation/verification and rate limiting respectively.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class PasswordResetService {

    private final PasswordResetRepo passwordResetRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final PasswordEncoder passwordEncoder;
    private final IdentityAccessConfigHelper identityAccessConfigHelper;
    private final OtpService otpService;
    private final RateLimitService rateLimitService;
    private final PasswordResetNotificationService notificationService;

    /**
     * Initiates a password reset flow.
     * <p>
     * Looks up the user by email or phone across both staff and patient tables.
     * If found, generates and sends an OTP via the appropriate channel.
     *
     * @param metadata request metadata (IP address, user agent)
     * @param req      initiate reset request
     * @return response with reset ID and masked identifier
     * @throws PasswordResetException if user not found or channel is disabled
     */
    @Transactional
    public InitiateResetRes initiateReset(@Valid RequestMetadata metadata, @Valid InitiateResetReq req) {
        Long facilityId = req.getFacilityId();
        String email = req.getEmail() != null ? req.getEmail().trim() : null;
        String phone = req.getPhone() != null ? req.getPhone().trim() : null;
        String identifier = req.getIdentifier();
        IdentifierType identifierType = req.getIdentifierType();

        // 1. Find user - get staffId or patientId
        UserLookupResult userResult = findUser(facilityId, email, phone);
        if (userResult == null) {
            log.warn("Password reset requested for non-existent user: email={}, phone={} in facility: {}",
                    email, phone, facilityId);
            throw new PasswordResetException(
                    "No account found with this identifier.",
                    PasswordResetException.Reason.USER_NOT_FOUND
            );
        }

        // 2. Determine OTP channel (null for email, SMS/WHATSAPP for phone)
        PhoneOtpChannel phoneChannel = determinePhoneOtpChannel(identifierType, req.getPhoneOtpChannel());
        validateChannelEnabled(facilityId, identifierType, phoneChannel);

        // 3. Get rate limit config for PASSWORD_RESET intent
        RateLimitConfig config = identityAccessConfigHelper.getPasswordResetRateLimitConfig(facilityId);

        // 4. Check rate limits
        LocalDateTime windowStart = rateLimitService.getWindowStart(config.getWindowMinutes());
        long ipCount = passwordResetRepo.countAttemptsByIp(metadata.getIpAddress(), windowStart);
        long idCount = passwordResetRepo.countAttemptsByIdentifier(identifier, windowStart);
        rateLimitService.checkRateLimit(identifier, metadata.getIpAddress(), config, ipCount, idCount);

        // 5. Expire previous pending requests for this user
        LocalDateTime now = LocalDateTime.now();
        if (userResult.staffId != null) {
            passwordResetRepo.expirePendingRequestsForStaff(
                    facilityId, userResult.staffId,
                    PasswordResetStatus.PENDING, PasswordResetStatus.EXPIRED, now
            );
        } else {
            passwordResetRepo.expirePendingRequestsForPatient(
                    facilityId, userResult.patientId,
                    PasswordResetStatus.PENDING, PasswordResetStatus.EXPIRED, now
            );
        }

        // 6. Generate OTP using shared service
        String plainOtp = otpService.generateOtp();
        String hashedOtp = otpService.hashOtp(plainOtp);

        // 7. Create password reset entity
        PasswordResetEntity entity = new PasswordResetEntity();
        entity.setFacilityId(facilityId);
        entity.setStaffId(userResult.staffId);
        entity.setPatientId(userResult.patientId);
        entity.setEmail(email);
        entity.setPhone(phone);
        entity.setPhoneOtpChannel(phoneChannel);
        entity.setCodeHash(hashedOtp);
        entity.setExpiresAt(now.plusMinutes(config.getOtpExpiryMinutes()));
        entity.setIpAddress(metadata.getIpAddress());
        entity.setUserAgent(metadata.getUserAgent());
        passwordResetRepo.save(entity);

        // 8. Send OTP notification after transaction commit
        final int expiryMinutes = config.getOtpExpiryMinutes();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationService.sendOtp(entity, plainOtp, expiryMinutes);
            }
        });

        // 9. Build response
        InitiateResetRes response = new InitiateResetRes();
        response.setResetId(entity.getId());
        response.setMaskedIdentifier(maskIdentifier(email, phone, identifierType));
        response.setChannel(phoneChannel != null ? phoneChannel.name() : "EMAIL");
        return response;
    }

    /**
     * Resends an OTP for an existing password reset.
     *
     * @param metadata request metadata (IP address, user agent)
     * @param req      resend OTP request
     * @return response with new reset ID
     * @throws PasswordResetException if reset not found or channel disabled
     */
    @Transactional
    public InitiateResetRes resendOtp(@Valid RequestMetadata metadata, @Valid ResendOtpReq req) {
        Long facilityId = req.getFacilityId();

        // 1. Fetch original reset request
        PasswordResetEntity original = passwordResetRepo.findByFacilityIdAndId(facilityId, req.getResetId())
                .orElseThrow(() -> new PasswordResetException(
                        "Reset session not found.",
                        PasswordResetException.Reason.VERIFICATION_NOT_FOUND
                ));

        // 2. Validate status
        if (original.getStatus() != PasswordResetStatus.PENDING) {
            throw new PasswordResetException(
                    "Reset session is no longer valid.",
                    PasswordResetException.Reason.VERIFICATION_NOT_FOUND
            );
        }

        // 3. Determine channel (use new channel if provided, otherwise keep original)
        PhoneOtpChannel phoneChannel = req.getNewChannel() != null ? req.getNewChannel() : original.getPhoneOtpChannel();
        IdentifierType identifierType = original.getEmail() != null ? IdentifierType.EMAIL : IdentifierType.PHONE;
        validateChannelEnabled(facilityId, identifierType, phoneChannel);

        // 4. Get rate limit config
        RateLimitConfig config = identityAccessConfigHelper.getPasswordResetRateLimitConfig(facilityId);

        // 5. Check rate limits
        LocalDateTime windowStart = rateLimitService.getWindowStart(config.getWindowMinutes());
        String identifier = original.getIdentifier();
        long ipCount = passwordResetRepo.countAttemptsByIp(metadata.getIpAddress(), windowStart);
        long idCount = passwordResetRepo.countAttemptsByIdentifier(identifier, windowStart);
        rateLimitService.checkRateLimit(identifier, metadata.getIpAddress(), config, ipCount, idCount);

        // 6. Expire the original request
        LocalDateTime now = LocalDateTime.now();
        original.setStatus(PasswordResetStatus.EXPIRED);
        original.setUpdatedAt(now);
        passwordResetRepo.save(original);

        // 7. Generate new OTP
        String plainOtp = otpService.generateOtp();
        String hashedOtp = otpService.hashOtp(plainOtp);

        // 8. Create new password reset entity
        PasswordResetEntity entity = new PasswordResetEntity();
        entity.setFacilityId(facilityId);
        entity.setStaffId(original.getStaffId());
        entity.setPatientId(original.getPatientId());
        entity.setEmail(original.getEmail());
        entity.setPhone(original.getPhone());
        entity.setPhoneOtpChannel(phoneChannel);
        entity.setCodeHash(hashedOtp);
        entity.setExpiresAt(now.plusMinutes(config.getOtpExpiryMinutes()));
        entity.setIpAddress(metadata.getIpAddress());
        entity.setUserAgent(metadata.getUserAgent());
        passwordResetRepo.save(entity);

        // 9. Send OTP notification after transaction commit
        final int expiryMinutes = config.getOtpExpiryMinutes();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationService.sendOtp(entity, plainOtp, expiryMinutes);
            }
        });

        // 10. Build response
        InitiateResetRes response = new InitiateResetRes();
        response.setResetId(entity.getId());
        response.setMaskedIdentifier(maskIdentifier(original.getEmail(), original.getPhone(), identifierType));
        response.setChannel(phoneChannel != null ? phoneChannel.name() : "EMAIL");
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
        Long facilityId = req.getFacilityId();

        // 1. Fetch reset entity
        PasswordResetEntity entity = passwordResetRepo.findByFacilityIdAndId(facilityId, req.getResetId())
                .orElseThrow(() -> new PasswordResetException(
                        "Reset session not found.",
                        PasswordResetException.Reason.VERIFICATION_NOT_FOUND
                ));

        // 2. Validate status
        if (entity.getStatus() == PasswordResetStatus.VERIFIED) {
            throw new PasswordResetException(
                    "OTP already verified.",
                    PasswordResetException.Reason.ALREADY_VERIFIED
            );
        }

        if (entity.getStatus() != PasswordResetStatus.PENDING) {
            throw new PasswordResetException(
                    "Reset session is no longer valid.",
                    PasswordResetException.Reason.VERIFICATION_NOT_FOUND
            );
        }

        // 3. Get max attempts from config
        RateLimitConfig config = identityAccessConfigHelper.getPasswordResetRateLimitConfig(facilityId);
        int maxAttempts = config.getMaxInputAttempts();

        // 4. Check if max attempts already exceeded
        if (entity.getAttempts() >= maxAttempts) {
            entity.setStatus(PasswordResetStatus.FAILED);
            passwordResetRepo.save(entity);
            throw new PasswordResetException(
                    "Maximum verification attempts exceeded.",
                    PasswordResetException.Reason.MAX_ATTEMPTS_EXCEEDED
            );
        }

        // 5. Check expiry
        if (entity.isExpired()) {
            entity.setStatus(PasswordResetStatus.EXPIRED);
            passwordResetRepo.save(entity);
            throw new PasswordResetException(
                    "Verification code expired.",
                    PasswordResetException.Reason.OTP_EXPIRED
            );
        }

        // 6. Verify OTP using shared service
        if (otpService.verifyOtp(req.getCode(), entity.getCodeHash())) {
            entity.setStatus(PasswordResetStatus.VERIFIED);
            passwordResetRepo.save(entity);

            VerifyOtpRes response = new VerifyOtpRes();
            response.setResetId(entity.getId());
            response.setSuccess(true);
            return response;
        }

        // 7. Increment attempts on failure
        entity.setAttempts(entity.getAttempts() + 1);

        // Check if this caused max attempts to be exceeded
        if (entity.getAttempts() >= maxAttempts) {
            entity.setStatus(PasswordResetStatus.FAILED);
            passwordResetRepo.save(entity);
            throw new PasswordResetException(
                    "Maximum verification attempts exceeded.",
                    PasswordResetException.Reason.MAX_ATTEMPTS_EXCEEDED
            );
        }

        passwordResetRepo.save(entity);
        throw new PasswordResetException(
                "Invalid verification code.",
                PasswordResetException.Reason.INVALID_CODE
        );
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

        // 1. Fetch and validate reset entity
        PasswordResetEntity entity = passwordResetRepo.findByFacilityIdAndId(facilityId, req.getResetId())
                .orElseThrow(() -> new PasswordResetException(
                        "Reset session not found.",
                        PasswordResetException.Reason.VERIFICATION_NOT_FOUND
                ));

        // 2. Validate status
        if (entity.getStatus() != PasswordResetStatus.VERIFIED) {
            throw new PasswordResetException(
                    "OTP verification not completed.",
                    PasswordResetException.Reason.VERIFICATION_NOT_CONFIRMED
            );
        }

        // 3. Update password
        String encodedPassword = passwordEncoder.encode(req.getNewPassword());
        boolean updated = updateUserPassword(entity, encodedPassword);

        if (!updated) {
            log.error("Failed to update password - user not found: staffId={}, patientId={} in facility: {}",
                    entity.getStaffId(), entity.getPatientId(), facilityId);
            throw new PasswordResetException(
                    "Unable to update password. Please contact support.",
                    PasswordResetException.Reason.USER_NOT_FOUND
            );
        }

        // 4. Mark reset as completed
        entity.setStatus(PasswordResetStatus.COMPLETED);
        passwordResetRepo.save(entity);

        log.info("Password reset successful for user: staffId={}, patientId={} in facility: {}",
                entity.getStaffId(), entity.getPatientId(), facilityId);
    }

    // =========================================================================
    // Private Helper Methods
    // =========================================================================

    /**
     * Result of a user lookup.
     */
    private record UserLookupResult(Long staffId, Long patientId) {
    }

    /**
     * Finds a user by email or phone across both staff and patient tables.
     */
    private UserLookupResult findUser(Long facilityId, String email, String phone) {
        // Check by email first
        if (email != null && !email.isEmpty()) {
            Optional<StaffEntity> staffOpt = staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, email);
            if (staffOpt.isPresent()) {
                return new UserLookupResult(staffOpt.get().getStaffId(), null);
            }

            Optional<PatientEntity> patientOpt = patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, email);
            if (patientOpt.isPresent()) {
                return new UserLookupResult(null, patientOpt.get().getPatientId());
            }
        }

        // Check by phone
        if (phone != null && !phone.isEmpty()) {
            Optional<StaffEntity> staffOpt = staffRepo.findFirstByFacilityIdAndPhone(facilityId, phone);
            if (staffOpt.isPresent()) {
                return new UserLookupResult(staffOpt.get().getStaffId(), null);
            }

            Optional<PatientEntity> patientOpt = patientRepo.findFirstByFacilityIdAndPhone(facilityId, phone);
            if (patientOpt.isPresent()) {
                return new UserLookupResult(null, patientOpt.get().getPatientId());
            }
        }

        return null;
    }

    /**
     * Updates the password for the user associated with the reset entity.
     */
    private boolean updateUserPassword(PasswordResetEntity entity, String encodedPassword) {
        if (entity.getStaffId() != null) {
            Optional<StaffEntity> staffOpt = staffRepo.findById(entity.getStaffId());
            if (staffOpt.isPresent()) {
                StaffEntity staff = staffOpt.get();
                staff.setPasswordHash(encodedPassword);
                staffRepo.save(staff);
                return true;
            }
        }

        if (entity.getPatientId() != null) {
            Optional<PatientEntity> patientOpt = patientRepo.findById(entity.getPatientId());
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
     * Determines the phone OTP channel based on identifier type.
     * Returns null for email-based resets.
     */
    private PhoneOtpChannel determinePhoneOtpChannel(IdentifierType type, PhoneOtpChannel providedChannel) {
        if (type == IdentifierType.EMAIL) {
            return null; // No phone channel for email resets
        }
        // For phone, use provided channel or default to SMS
        return providedChannel != null ? providedChannel : PhoneOtpChannel.SMS;
    }

    /**
     * Validates that the specified channel is enabled for password reset.
     */
    private void validateChannelEnabled(Long facilityId, IdentifierType identifierType, PhoneOtpChannel phoneChannel) {
        Channels msgChannel;
        if (identifierType == IdentifierType.EMAIL) {
            msgChannel = Channels.EMAIL;
        } else {
            msgChannel = mapToMessagingChannel(phoneChannel);
        }
        
        boolean enabled = identityAccessConfigHelper.isPasswordResetChannelEnabled(facilityId, msgChannel);

        if (!enabled) {
            String channelName = identifierType == IdentifierType.EMAIL ? "EMAIL" : phoneChannel.name();
            throw new PasswordResetException(
                    "Password reset via " + channelName + " is not available.",
                    PasswordResetException.Reason.CHANNEL_DISABLED
            );
        }
    }

    /**
     * Maps PhoneOtpChannel to messaging Channels enum.
     */
    private Channels mapToMessagingChannel(PhoneOtpChannel channel) {
        return switch (channel) {
            case SMS -> Channels.SMS;
            case WHATSAPP -> Channels.WHATSAPP;
        };
    }

    /**
     * Masks an identifier for display.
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

        String maskedLocal;
        if (localPart.length() <= 2) {
            maskedLocal = localPart.charAt(0) + "***";
        } else {
            maskedLocal = localPart.charAt(0) + "***" + localPart.charAt(localPart.length() - 1);
        }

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
        return "****" + phone.substring(phone.length() - 4);
    }
}