package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.commons.models.RateLimitConfig;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpEncoder;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Handles verification flow: initiate -> verify OTP -> mark as verified.
 */
@Service
@RequiredArgsConstructor
@Validated
public class VerificationService {

    private final VerificationRepo verificationRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final IdentityAccessConfigHelper identityAccessConfigHelper;
    private final OtpEncoder otpEncoder;
    private final VerificationRateLimitService rateLimitService;
    private final VerificationNotificationService notificationService;
    private final AppMessageSource ms;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;

    //#region Verification Configuration

    /**
     * Phone verification configuration for the current actor.
     */
    public PhoneVerificationConfig getPhoneVerificationConfig(@NotNull CurrentActor actor) {
        Long facilityId = actor.getFacilityId();
        Integer codeLength = identityAccessConfigHelper.getOtpLength(facilityId);
        boolean enabled, required;
        List<PhoneOtpChannel> phoneOtpChannels;
        PhoneOtpChannel defaultPhoneOtpChannel;
        if (actor.getType().isStaff()) {
            enabled = identityAccessConfigHelper.getStaffPhoneVerificationEnabled(facilityId);
            required = identityAccessConfigHelper.getStaffPhoneVerificationRequired(facilityId);
            phoneOtpChannels = identityAccessConfigHelper.getStaffPhoneVerificationOtpChannels(facilityId);
            defaultPhoneOtpChannel = identityAccessConfigHelper.getStaffPhoneVerificationDefaultOtpChannel(facilityId);
        } else if (actor.getType().isPatient()) {
            enabled = identityAccessConfigHelper.getPatientPhoneVerificationEnabled(facilityId);
            required = identityAccessConfigHelper.getPatientPhoneVerificationRequired(facilityId);
            phoneOtpChannels = identityAccessConfigHelper.getPatientPhoneVerificationOtpChannels(facilityId);
            defaultPhoneOtpChannel = identityAccessConfigHelper.getPatientPhoneVerificationDefaultOtpChannel(facilityId);
        } else {
            throw new UnsupportedOperationException("Phone verification config not supported for type: " + actor.getType().getValue());
        }

        // Safeguards to avoid misconfiguration
        if (enabled) {
            if (phoneOtpChannels.isEmpty()) {
                throw new IllegalStateException("No phone OTP channels configured for facility ID: " + facilityId);
            }
            if (defaultPhoneOtpChannel == null || !phoneOtpChannels.contains(defaultPhoneOtpChannel)) {
                throw new IllegalStateException("Default phone OTP channel is not in the list of enabled channels for facility ID: " + facilityId);
            }
        } else {
            if (required) {
                throw new IllegalStateException("Phone verification cannot be required when it is disabled for facility ID: " + facilityId);
            }
        }

        PhoneVerificationConfig config = new PhoneVerificationConfig();
        config.setCodeLength(codeLength);
        config.setEnabled(enabled);
        config.setRequired(required);
        config.setPhoneOtpChannels(phoneOtpChannels);
        config.setDefaultPhoneOtpChannel(defaultPhoneOtpChannel);
        return config;
    }

    /**
     * Email Verification configuration for the current actor.
     */
    public EmailVerificationConfig getEmailVerificationConfig(@NotNull CurrentActor actor) {
        Long facilityId = actor.getFacilityId();
        Integer codeLength = identityAccessConfigHelper.getOtpLength(facilityId);
        boolean enabled, required;
        if (actor.getType().isStaff()) {
            enabled = identityAccessConfigHelper.getStaffEmailVerificationEnabled(facilityId);
            required = identityAccessConfigHelper.getStaffEmailVerificationRequired(facilityId);
        } else if (actor.getType().isPatient()) {
            enabled = identityAccessConfigHelper.getPatientEmailVerificationEnabled(facilityId);
            required = identityAccessConfigHelper.getPatientEmailVerificationRequired(facilityId);
        } else {
            throw new UnsupportedOperationException("Email verification config not supported for type: " + actor.getType().getValue());
        }

        // Safeguard to avoid misconfiguration
        if (!enabled && required) {
            throw new IllegalStateException("Email verification cannot be required when it is disabled for facility ID: " + facilityId);
        }

        EmailVerificationConfig config = new EmailVerificationConfig();
        config.setCodeLength(codeLength);
        config.setEnabled(enabled);
        config.setRequired(required);
        return config;
    }
    //#endregion


    // #region Initiate Verification

    /**
     * Initiates email or phone verification by sending OTP to user.
     */
    @Transactional
    public InitiateVerificationRes initiateVerification(@NotNull CurrentActor actor, @Valid @NotNull RequestMetadata metadata, @Valid InitiateVerificationReq req) {
        // Trim all string inputs
        StringTrimmer.trimAllStringsToNull(req);

        // Perform Basic Request Validations
        validateInitiateRequestRequest(actor, req);

        // Fetch UserEntity Entity
        UserEntity userEntity = null;
        if (actor.getType().isStaff()) {
            userEntity = staffHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId()).getValue();
        } else if (actor.getType().isPatient()) {
            userEntity = patientHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId()).getValue();
        }


        // Determine OTP channel for phone verification
//        PhoneOtpChannel phoneChannel = null;
//        if (VerificationIntent.EXISTING_PHONE_VERIFICATION.equals(intent)) {
//            phoneChannel = req.getPhoneOtpChannel() != null ? req.getPhoneOtpChannel() : PhoneOtpChannel.SMS;
//        }
//
//        validateChannelEnabled(facilityId, identifierType, phoneChannel, MIdentityAccess.verification_initiate_failed_title);
//
//        // Rate limiting
//        RateLimitConfig config = checkRateLimit(facilityId, identifier, metadata);
//
//        // Expire previous pending requests for same user and intent
//        LocalDateTime now = LocalDateTime.now();
//        if (staffId != null) {
//            verificationRepo.expirePendingRequestsForStaff(facilityId, staffId, intent, VerificationStatus.PENDING, VerificationStatus.EXPIRED, now);
//        } else {
//            verificationRepo.expirePendingRequestsForPatient(facilityId, patientId, intent, VerificationStatus.PENDING, VerificationStatus.EXPIRED, now);
//        }
//
//        // Create and send OTP
//        OtpResult result = createVerificationEntity(facilityId, staffId, patientId, intent, email, phone, phoneChannel, config, metadata);
//        sendOtpAfterCommit(result, config.getOtpExpiryMinutes());
//
//        return buildResponse(result.entity);
        return null;
    }


    /**
     * Validates
     * - That the intent matches the provided identifier type.
     */
    private void validateInitiateRequestRequest(CurrentActor actor, InitiateVerificationReq req) {
        // Validate the intent and identifier combinations
        VerificationIntent intent = req.getIntent();
        IdentifierType identifierType = null;

        if (VerificationIntent.EXISTING_EMAIL_VERIFICATION.equals(intent) || VerificationIntent.NEW_EMAIL_VERIFICATION.equals(intent)) {
            if (req.getEmail() == null && intent.equals(VerificationIntent.NEW_EMAIL_VERIFICATION)) {
                // New email verification requires email to be provided
                throw failInitiate(HttpError.badRequest(ms.get(MError.field_required, "email")));
            }
            identifierType = IdentifierType.EMAIL;
            req.setPhone(null); // Clear phone to avoid confusion
        } else if (VerificationIntent.EXISTING_PHONE_VERIFICATION.equals(intent) || VerificationIntent.NEW_PHONE_VERIFICATION.equals(intent)) {
            if (req.getPhone() == null && intent.equals(VerificationIntent.NEW_PHONE_VERIFICATION)) {
                // New phone verification requires phone to be provided
                throw failInitiate(HttpError.badRequest(ms.get(MError.field_required, "phone")));
            }
            identifierType = IdentifierType.PHONE;
            req.setEmail(null); // Clear email to avoid confusion
        } else {
            throw failInitiate(HttpError.badRequest(ms.get(MError.field_invalid_reasoned, "intent", "Invalid verification intent")));
        }
    }


    // #endregion

    // #region Resend OTP

    /**
     * Resends OTP for an existing verification. Optionally switch phone channel.
     */
    @Transactional
    public InitiateVerificationRes resendOtp(@Valid RequestMetadata metadata, @Valid ResendVerificationOtpReq req) {
        VerificationEntity original = verificationRepo.findByVerificationId(req.getVerificationId()).orElseThrow(() -> failResend(HttpError.badRequest(ms.get(MIdentityAccess.verification_session_not_found_detail))));

        Long facilityId = original.getFacilityId();

        if (!VerificationStatus.PENDING.equals(original.getStatus())) {
            throw failResend(HttpError.badRequest(ms.get(MIdentityAccess.verification_session_not_found_detail)));
        }

        // Determine channel (use new if provided)
        PhoneOtpChannel phoneChannel = req.getNewChannel() != null ? req.getNewChannel() : original.getPhoneOtpChannel();
        IdentifierType identifierType = original.isEmailVerification() ? IdentifierType.EMAIL : IdentifierType.PHONE;
        validateChannelEnabled(facilityId, identifierType, phoneChannel, MIdentityAccess.verification_resend_failed_title);

        // Rate limiting
        String identifier = original.getIdentifier();
        RateLimitConfig config = checkRateLimit(facilityId, identifier, metadata);

        // Expire original
        LocalDateTime now = LocalDateTime.now();
        original.setStatus(VerificationStatus.EXPIRED);
        original.setUpdatedAt(now);
        verificationRepo.save(original);

        // Create and send OTP
        OtpResult result = createVerificationEntity(facilityId, original.getStaffId(), original.getPatientId(), original.getIntent(), original.getEmail(), original.getPhone(), phoneChannel, config, metadata);
        sendOtpAfterCommit(result, config.getOtpExpiryMinutes());

        return buildResponse(result.entity);
    }

    // #endregion

    // #region Verify OTP

    /**
     * Verifies the OTP code and marks email/phone as verified.
     */
    @Transactional
    public VerifyOtpRes verifyOtp(@Valid VerifyOtpReq req) {
        VerificationEntity entity = verificationRepo.findByVerificationId(req.getVerificationId()).orElseThrow(() -> failVerify(HttpError.badRequest(ms.get(MIdentityAccess.verification_session_not_found_detail))));

        if (VerificationStatus.VERIFIED.equals(entity.getStatus())) {
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.verification_already_verified_detail)));
        }

        if (!VerificationStatus.PENDING.equals(entity.getStatus())) {
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.verification_session_not_found_detail)));
        }

        RateLimitConfig config = identityAccessConfigHelper.getVerificationRateLimitConfig(entity.getFacilityId());
        int maxAttempts = config.getMaxInputAttempts();

        if (entity.getAttempts() >= maxAttempts) {
            entity.setStatus(VerificationStatus.FAILED);
            verificationRepo.save(entity);
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.verification_max_attempts_detail)));
        }

        if (entity.isExpired()) {
            entity.setStatus(VerificationStatus.EXPIRED);
            verificationRepo.save(entity);
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.verification_otp_expired_detail)));
        }

        if (otpEncoder.verifyOtp(req.getCode(), entity.getCodeHash())) {
            entity.setStatus(VerificationStatus.VERIFIED);
            verificationRepo.save(entity);

            // Update user's verification status
            boolean updated = updateUserVerificationStatus(entity);
            if (!updated) {
                throw failVerify(HttpError.serverError(ms.get(MIdentityAccess.verification_update_failed_detail)));
            }

            VerifyOtpRes response = new VerifyOtpRes();
            response.setVerificationId(entity.getVerificationId());
            return response;
        }

        entity.setAttempts(entity.getAttempts() + 1);

        if (entity.getAttempts() >= maxAttempts) {
            entity.setStatus(VerificationStatus.FAILED);
            verificationRepo.save(entity);
            throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.verification_max_attempts_detail)));
        }

        verificationRepo.save(entity);
        throw failVerify(HttpError.badRequest(ms.get(MIdentityAccess.verification_invalid_code_detail)));
    }

    // #endregion

    // #region Error Helpers

    private HttpException failInitiate(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.verification_initiate_failed_title), error);
    }

    private HttpException failResend(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.verification_resend_failed_title), error);
    }

    private HttpException failVerify(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.verification_verify_failed_title), error);
    }

    // #endregion

    // #region Rate Limiting

    private RateLimitConfig checkRateLimit(Long facilityId, String identifier, RequestMetadata metadata) {
        RateLimitConfig config = identityAccessConfigHelper.getVerificationRateLimitConfig(facilityId);
        LocalDateTime windowStart = LocalDateTime.now().minusMinutes(config.getWindowMinutes());
        long ipCount = verificationRepo.countAttemptsByIp(metadata.getIpAddress(), windowStart);
        long idCount = verificationRepo.countAttemptsByIdentifier(identifier, windowStart);
        rateLimitService.checkRateLimit(identifier, metadata.getIpAddress(), config, ipCount, idCount);
        return config;
    }

    // #endregion

    // #region OTP Management

    private record OtpResult(VerificationEntity entity, String plainOtp) {
    }

    private OtpResult createVerificationEntity(Long facilityId, Long staffId, Long patientId, VerificationIntent intent, String email, String phone, PhoneOtpChannel phoneChannel, RateLimitConfig config, RequestMetadata metadata) {
        String plainOtp = otpEncoder.generateOtp();
        String hashedOtp = otpEncoder.hashOtp(plainOtp);
        LocalDateTime now = LocalDateTime.now();

        VerificationEntity entity = new VerificationEntity();
        entity.setFacilityId(facilityId);
        entity.setStaffId(staffId);
        entity.setPatientId(patientId);
        entity.setIntent(intent);
        entity.setEmail(email);
        entity.setPhone(phone);
        entity.setPhoneOtpChannel(phoneChannel);
        entity.setCodeHash(hashedOtp);
        entity.setExpiresAt(now.plusMinutes(config.getOtpExpiryMinutes()));
        entity.setIpAddress(metadata.getIpAddress());
        entity.setUserAgent(metadata.getUserAgent());
        verificationRepo.save(entity);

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

    // #region Verification Status Helpers

    /**
     * Updates the user's email/phone and marks it as verified.
     * This handles both first-time verification and email/phone change flows.
     */
    private boolean updateUserVerificationStatus(VerificationEntity entity) {
        LocalDateTime now = LocalDateTime.now();

        if (entity.getStaffId() != null) {
            return staffRepo.findById(entity.getStaffId()).map(staff -> {
                if (entity.isEmailVerification()) {
                    // Update email (handles both first-time and change)
                    staff.setEmail(entity.getEmail());
                    staff.setIsEmailVerified(true);
                    staff.setEmailVerifiedAt(now);
                } else {
                    // Update phone (handles both first-time and change)
                    staff.setPhone(entity.getPhone());
                    staff.setIsPhoneVerified(true);
                    staff.setPhoneVerifiedAt(now);
                }
                staffRepo.save(staff);
                return true;
            }).orElse(false);
        }

        if (entity.getPatientId() != null) {
            return patientRepo.findById(entity.getPatientId()).map(patient -> {
                if (entity.isEmailVerification()) {
                    // Update email (handles both first-time and change)
                    patient.setEmail(entity.getEmail());
                    patient.setIsEmailVerified(true);
                    patient.setEmailVerifiedAt(now);
                } else {
                    // Update phone (handles both first-time and change)
                    patient.setPhone(entity.getPhone());
                    patient.setIsPhoneVerified(true);
                    patient.setPhoneVerifiedAt(now);
                }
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

        if (!identityAccessConfigHelper.isVerificationChannelEnabled(facilityId, msgChannel)) {
            String channelName = IdentifierType.EMAIL.equals(identifierType) ? Channels.EMAIL.name() : phoneChannel.name();
            throw HttpException.fromError(ms.get(titleKey), HttpError.badRequest(ms.get(MIdentityAccess.verification_channel_disabled_detail, channelName)));
        }
    }

    // #endregion

    // #region Response Builder

    private InitiateVerificationRes buildResponse(VerificationEntity entity) {
        InitiateVerificationRes response = new InitiateVerificationRes();
        response.setVerificationId(entity.getVerificationId());
        if (entity.isEmailVerification()) {
            response.setMaskedEmail(IdentifierUtil.maskEmail(entity.getEmail()));
        } else {
            response.setMaskedPhone(IdentifierUtil.maskPhone(entity.getPhone()));
        }
        response.setPhoneOtpChannel(entity.getPhoneOtpChannel());
        return response;
    }

    // #endregion
}
