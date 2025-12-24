package sentia.aryamba.clinic_mgmt.modules.passwordreset.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.entities.PasswordResetEntity;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.*;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.repo.PasswordResetRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpEncoder;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.verification.models.RateLimitConfig;
import sentia.aryamba.clinic_mgmt.modules.verification.services.RateLimitService;

import java.time.LocalDateTime;

/**
 * Handles password reset flow: initiate -> verify OTP -> reset password.
 */
@Service
@RequiredArgsConstructor
@Validated
public class PasswordResetService {

    private final PasswordResetRepo passwordResetRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final PasswordService passwordService;
    private final IdentityAccessConfigHelper identityAccessConfigHelper;
    private final OtpEncoder otpEncoder;
    private final RateLimitService rateLimitService;
    private final PasswordResetNotificationService notificationService;
    private final AppMessageSource ms;

    // #region Initiate Reset

    /**
     * Initiates password reset by sending OTP to user's email or phone.
     */
    @Transactional
    public InitiateResetRes initiateReset(@Valid RequestMetadata metadata, @Valid InitiateResetReq req) {
        Long facilityId = req.getFacilityId();
        UserType userType = req.getUserType();
        String email = StringUtils.trimToNull(req.getEmail());
        String phone = StringUtils.trimToNull(req.getPhone());
        String identifier = email != null ? email : phone;

        // Determine identifier type
        IdentifierType identifierType = IdentifierUtil.getIdentifierType(identifier);
        if (identifierType == null) {
            throw failInitiate(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_invalid_identifier_detail)));
        }

        // Find active userEntity by type
        UserLookupResult lookupResult = findUser(facilityId, userType, email, phone);
        if (lookupResult.user == null) {
            throw failInitiate(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_user_not_found_detail)));
        }
        if (!lookupResult.isActive) {
            throw failInitiate(HttpError.badRequest(ms.get(MIdentityAccess.user_inactive_detail)));
        }

        // Find user IDs
        UserEntity userEntity = lookupResult.user;
        Long staffId = userEntity instanceof StaffEntity ? ((StaffEntity) userEntity).getStaffId() : null;
        Long patientId = userEntity instanceof PatientEntity ? ((PatientEntity) userEntity).getPatientId() : null;

        // Determine OTP channel
        PhoneOtpChannel phoneChannel = null;
        if (IdentifierType.PHONE.equals(identifierType)) {
            phoneChannel = req.getPhoneOtpChannel() != null ? req.getPhoneOtpChannel() : PhoneOtpChannel.SMS;
        }

        validateChannelEnabled(facilityId, identifierType, phoneChannel, MIdentityAccess.password_reset_initiate_failed_title);

        // Rate limiting
        RateLimitConfig config = checkRateLimit(facilityId, identifier, metadata);

        // Expire previous pending requests
        LocalDateTime now = LocalDateTime.now();
        if (staffId != null) {
            passwordResetRepo.expirePendingRequestsForStaff(facilityId, staffId, PasswordResetStatus.PENDING, PasswordResetStatus.EXPIRED, now);
        } else {
            passwordResetRepo.expirePendingRequestsForPatient(facilityId, patientId, PasswordResetStatus.PENDING, PasswordResetStatus.EXPIRED, now);
        }

        // Create and send OTP
        OtpResult result = createResetEntity(facilityId, staffId, patientId, email, phone, phoneChannel, config, metadata);
        sendOtpAfterCommit(result, config.getOtpExpiryMinutes());

        return buildResponse(result.entity);
    }

    // #endregion

    // #region Resend OTP

    /**
     * Resends OTP for an existing password reset. Optionally switch phone channel.
     */
    @Transactional
    public InitiateResetRes resendOtp(@Valid RequestMetadata metadata, @Valid ResendOtpReq req) {
        PasswordResetEntity original = passwordResetRepo.findByPasswordResetId(req.getPasswordResetId()).orElseThrow(() -> failResend(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_session_not_found_detail))));

        Long facilityId = original.getFacilityId();

        if (!PasswordResetStatus.PENDING.equals(original.getStatus())) {
            throw failResend(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_session_not_found_detail)));
        }

        // Determine channel (use new if provided)
        PhoneOtpChannel phoneChannel = req.getNewChannel() != null ? req.getNewChannel() : original.getPhoneOtpChannel();
        IdentifierType identifierType = original.isEmailReset() ? IdentifierType.EMAIL : IdentifierType.PHONE;
        validateChannelEnabled(facilityId, identifierType, phoneChannel, MIdentityAccess.password_reset_resend_failed_title);

        // Rate limiting
        String identifier = original.getIdentifier();
        RateLimitConfig config = checkRateLimit(facilityId, identifier, metadata);

        // Expire original
        LocalDateTime now = LocalDateTime.now();
        original.setStatus(PasswordResetStatus.EXPIRED);
        original.setUpdatedAt(now);
        passwordResetRepo.save(original);

        // Create and send OTP
        OtpResult result = createResetEntity(
                facilityId, original.getStaffId(), original.getPatientId(),
                original.getEmail(), original.getPhone(), phoneChannel, config, metadata
        );
        sendOtpAfterCommit(result, config.getOtpExpiryMinutes());

        return buildResponse(result.entity);
    }

    // #endregion

    // #region Verify OTP

    /**
     * Verifies the OTP code.
     */
    @Transactional
    public VerifyOtpRes verifyOtp(@Valid VerifyOtpReq req) {
        PasswordResetEntity entity = passwordResetRepo.findByPasswordResetId(req.getPasswordResetId())
                .orElseThrow(() -> failVerify(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_session_not_found_detail))));

        if (PasswordResetStatus.VERIFIED.equals(entity.getStatus())) {
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_already_verified_detail)));
        }

        if (!PasswordResetStatus.PENDING.equals(entity.getStatus())) {
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_session_not_found_detail)));
        }

        RateLimitConfig config = identityAccessConfigHelper.getPasswordResetRateLimitConfig(entity.getFacilityId());
        int maxAttempts = config.getMaxInputAttempts();

        if (entity.getAttempts() >= maxAttempts) {
            entity.setStatus(PasswordResetStatus.FAILED);
            passwordResetRepo.save(entity);
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_max_attempts_detail)));
        }

        if (entity.isExpired()) {
            entity.setStatus(PasswordResetStatus.EXPIRED);
            passwordResetRepo.save(entity);
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_otp_expired_detail)));
        }

        if (otpEncoder.verifyOtp(req.getCode(), entity.getCodeHash())) {
            entity.setStatus(PasswordResetStatus.VERIFIED);
            passwordResetRepo.save(entity);

            VerifyOtpRes response = new VerifyOtpRes();
            response.setPasswordResetId(entity.getPasswordResetId());
            response.setSuccess(true);
            return response;
        }

        entity.setAttempts(entity.getAttempts() + 1);

        if (entity.getAttempts() >= maxAttempts) {
            entity.setStatus(PasswordResetStatus.FAILED);
            passwordResetRepo.save(entity);
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_max_attempts_detail)));
        }

        passwordResetRepo.save(entity);
        throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_invalid_code_detail)));
    }

    // #endregion

    // #region Reset Password

    /**
     * Resets password after OTP verification.
     */
    @Transactional
    public void resetPassword(@Valid ResetPasswordReq req) {
        PasswordResetEntity entity = passwordResetRepo.findByPasswordResetId(req.getPasswordResetId())
                .orElseThrow(() -> failReset(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_session_not_found_detail))));

        if (!PasswordResetStatus.VERIFIED.equals(entity.getStatus())) {
            throw failReset(HttpError.badRequest(ms.get(MIdentityAccess.password_reset_not_verified_detail)));
        }

        String encodedPassword = passwordService.encode(req.getNewPassword());
        boolean updated = updateUserPassword(entity, encodedPassword);

        if (!updated) {
            throw failReset(HttpError.serverError(ms.get(MIdentityAccess.password_reset_update_failed_detail)));
        }

        entity.setStatus(PasswordResetStatus.COMPLETED);
        passwordResetRepo.save(entity);
    }

    // #endregion

    // #region Error Helpers

    private HttpException failInitiate(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.password_reset_initiate_failed_title), error);
    }

    private HttpException failResend(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.password_reset_resend_failed_title), error);
    }

    private HttpException failVerify(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.password_reset_verify_failed_title), error);
    }

    private HttpException failReset(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.password_reset_change_failed_title), error);
    }

    // #endregion

    // #region Rate Limiting

    private RateLimitConfig checkRateLimit(Long facilityId, String identifier, RequestMetadata metadata) {
        RateLimitConfig config = identityAccessConfigHelper.getPasswordResetRateLimitConfig(facilityId);
        LocalDateTime windowStart = rateLimitService.getWindowStart(config.getWindowMinutes());
        long ipCount = passwordResetRepo.countAttemptsByIp(metadata.getIpAddress(), windowStart);
        long idCount = passwordResetRepo.countAttemptsByIdentifier(identifier, windowStart);
        rateLimitService.checkRateLimit(identifier, metadata.getIpAddress(), config, ipCount, idCount);
        return config;
    }

    // #endregion

    // #region OTP Management

    private record OtpResult(PasswordResetEntity entity, String plainOtp) {
    }

    private OtpResult createResetEntity(Long facilityId, Long staffId, Long patientId,
                                        String email, String phone, PhoneOtpChannel phoneChannel,
                                        RateLimitConfig config, RequestMetadata metadata) {
        String plainOtp = otpEncoder.generateOtp();
        String hashedOtp = otpEncoder.hashOtp(plainOtp);
        LocalDateTime now = LocalDateTime.now();

        PasswordResetEntity entity = new PasswordResetEntity();
        entity.setFacilityId(facilityId);
        entity.setStaffId(staffId);
        entity.setPatientId(patientId);
        entity.setEmail(email);
        entity.setPhone(phone);
        entity.setPhoneOtpChannel(phoneChannel);
        entity.setCodeHash(hashedOtp);
        entity.setExpiresAt(now.plusMinutes(config.getOtpExpiryMinutes()));
        entity.setIpAddress(metadata.getIpAddress());
        entity.setUserAgent(metadata.getUserAgent());
        passwordResetRepo.save(entity);

        return new OtpResult(entity, plainOtp);
    }

    private void sendOtpAfterCommit(OtpResult result, int expiryMinutes) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationService.sendOtp(result.entity, result.plainOtp, expiryMinutes);
            }
        });
    }

    // #endregion

    // #region User Lookup

    private record UserLookupResult(UserEntity user, boolean isActive) {
    }

    /**
     * Finds a user by type and email/phone. Returns result with user and active status.
     */
    private UserLookupResult findUser(Long facilityId, UserType userType, String email, String phone) {
        UserEntity user = null;

        if (userType.isStaff()) {
            if (email != null) {
                user = staffRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, email).orElse(null);
            }
            if (user == null && phone != null) {
                user = staffRepo.findFirstByFacilityIdAndPhone(facilityId, phone).orElse(null);
            }
        } else {
            if (email != null) {
                user = patientRepo.findFirstByFacilityIdAndEmailIgnoreCase(facilityId, email).orElse(null);
            }
            if (user == null && phone != null) {
                user = patientRepo.findFirstByFacilityIdAndPhone(facilityId, phone).orElse(null);
            }
        }

        if (user == null) {
            return new UserLookupResult(null, false);
        }
        return new UserLookupResult(user, Boolean.TRUE.equals(user.getIsActive()));
    }

    // #endregion

    // #region Password Update

    private boolean updateUserPassword(PasswordResetEntity entity, String encodedPassword) {
        if (entity.getStaffId() != null) {
            return staffRepo.findById(entity.getStaffId()).map(staff -> {
                staff.setPasswordHash(encodedPassword);
                staffRepo.save(staff);
                return true;
            }).orElse(false);
        }
        if (entity.getPatientId() != null) {
            return patientRepo.findById(entity.getPatientId()).map(patient -> {
                patient.setPasswordHash(encodedPassword);
                patientRepo.save(patient);
                return true;
            }).orElse(false);
        }
        return false;
    }

    // #endregion

    // #region Validation

    private void validateChannelEnabled(Long facilityId, IdentifierType identifierType, PhoneOtpChannel phoneChannel, MIdentityAccess titleKey) {
        Channels msgChannel = IdentifierType.EMAIL.equals(identifierType) ? Channels.EMAIL : (PhoneOtpChannel.WHATSAPP.equals(phoneChannel) ? Channels.WHATSAPP : Channels.SMS);

        if (!identityAccessConfigHelper.isPasswordResetChannelEnabled(facilityId, msgChannel)) {
            String channelName = IdentifierType.EMAIL.equals(identifierType) ? Channels.EMAIL.name() : phoneChannel.name();
            throw HttpException.fromError(ms.get(titleKey), HttpError.badRequest(ms.get(MIdentityAccess.password_reset_channel_disabled_detail, channelName)));
        }
    }

    // #endregion

    // #region Response Builder

    private InitiateResetRes buildResponse(PasswordResetEntity entity) {
        InitiateResetRes response = new InitiateResetRes();
        response.setPasswordResetId(entity.getPasswordResetId());
        if (entity.isEmailReset()) {
            response.setMaskedEmail(IdentifierUtil.maskEmail(entity.getEmail()));
        } else {
            response.setMaskedPhone(IdentifierUtil.maskPhone(entity.getPhone()));
        }
        response.setPhoneOtpChannel(entity.getPhoneOtpChannel());
        return response;
    }

    // #endregion
}