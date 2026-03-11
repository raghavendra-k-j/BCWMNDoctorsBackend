package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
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
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.authentication.notification.models.EmailVerificationDto;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


/**
 * Email Verification Service.
 * Handles the complete email verification flow:
 * - Initiate: Send OTP to user's email
 * - Resend: Resend OTP with rate limiting and backoff
 * - Verify: Validate OTP and update user's email verification status
 * Works with VerificationHelper for common operations
 * and NotificationSender for async email delivery.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class EmailVerificationService {

    private final AppMessageSource ms;
    private final OtpGenerator otpGenerator;
    private final IDAConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;
    private final OtpRepo otpRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final VerificationRateLimitService rateLimitService;
    private final NotificationSender notificationSender;
    private final NotificationDtoHelper notificationDtoHelper;
    private final VerificationHelper verificationHelper;
    private final DateTimeUtils dateTimeUtils;


    //#region Initiate Verification

    /**
     * Initiates a verification process:
     * <ol>
     *   <li>Validates the request</li>
     *   <li>Checks rate limits</li>
     *   <li>Creates verification and OTP records</li>
     *   <li>Triggers async email delivery after transaction commit</li>
     * </ol>
     */
    @Transactional
    public EmailVerificationInitRes initiateVerification(
            @NotNull RequestMetadata requestMetadata,
            @NotNull CurrentActor actor,
            @NotNull @Valid EmailVerificationInitReq req
    ) {
        StringTrimmer.trimAllStringsToNull(req);

        // Validate request
        validateInitReq(actor, req);

        // Check rate limit (throws exception if exceeded)
        rateLimitService.checkInitiateRateLimit(
                actor.getFacilityId(),
                actor.getType(),
                actor.getActorId(),
                req.getIntent()
        );

        // Create verification and OTP entities
        VerificationEntity verificationEntity = verificationHelper.createVerificationEntity(requestMetadata, actor, req.getIntent());
        verificationEntity.setEmail(req.getEmail());
        verificationRepo.saveAndFlush(verificationEntity);

        OtpEntity otpEntity = verificationHelper.createAndSaveOtp(verificationEntity, actor.getFacilityId());

        // Calculate next resend timing
        long initialDelaySeconds = rateLimitService.getInitialResendDelay(actor.getFacilityId(), req.getIntent());

        // Get OTP expiry config for response
        Long otpExpiryMinutes = (long) idaConfigHelper.getEmailVerificationOtpExpiryMinutes(actor.getFacilityId());

        // Prepare Response
        EmailVerificationInitRes res = new EmailVerificationInitRes();
        res.setActionId(verificationEntity.getActionId());
        res.setEmail(verificationEntity.getEmail());
        res.setExpiresAt(verificationEntity.getExpiresAt());
        res.setNextResendAt(LocalDateTime.now().plusSeconds(initialDelaySeconds));
        res.setOtpExpiryMinutes(otpExpiryMinutes);

        // Build notification and schedule after commit
        EmailVerificationDto dto = buildEmailVerificationDto(actor, otpEntity.getOtp());
        scheduleOtpNotification(otpEntity.getVerificationOtpId(), verificationEntity.getEmail(), dto);

        log.info("Email verification initiated for actionId={} email={}", verificationEntity.getActionId(), IdentifierUtil.maskEmail(verificationEntity.getEmail()));
        return res;
    }

    private void validateInitReq(CurrentActor actor, EmailVerificationInitReq req) {
        VerificationIntent intent = req.getIntent();
        if (!intent.isEmailVerification()) {
            throw new UnsupportedOperationException("Verification Intent " + intent + " not supported for email verification");
        }

        // Fetch user entity using helper
        var userRes = verificationHelper.findUserEntity(actor.getType(), actor.getFacilityId(), actor.getActorId());
        if (userRes.isError()) {
            failInitVerification(userRes.getError());
        }
        UserEntity userEntity = userRes.getValue();
        String currentEmail = userEntity.getEmail();

        // Validate based on intent
        if (VerificationIntent.UPDATE_EMAIL.equals(intent)) {
            String requestedEmail = req.getEmail();
            if (requestedEmail != null && requestedEmail.equalsIgnoreCase(currentEmail)) {
                failInitVerification(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_email_must_be_not_same_as_current_detail)));
            }

            // Check if email already exists for another user
            boolean emailExists = actor.getType().isStaff()
                    ? staffRepo.existsByFacilityIdAndEmailAndStaffIdNot(actor.getFacilityId(), requestedEmail, Long.parseLong(actor.getActorId()))
                    : patientRepo.existsByFacilityIdAndEmailAndPatientIdNot(actor.getFacilityId(), requestedEmail, actor.getActorId());

            if (emailExists) {
                failInitVerification(HttpError.conflict(ms.get(MIdentityAccess.email_verification_email_already_exists_detail)));
            }
        } else if (VerificationIntent.VERIFY_EMAIL.equals(intent)) {
            if (currentEmail == null) {
                failInitVerification(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_account_must_have_email_detail)));
            }
            String requestedEmail = req.getEmail();
            if (requestedEmail == null || !requestedEmail.equalsIgnoreCase(currentEmail)) {
                failInitVerification(HttpError.badRequest(ms.get(MIdentityAccess.email_must_match_be_same_as_current_email_detail)));
            }
            if (Boolean.TRUE.equals(userEntity.getIsEmailVerified())) {
                failInitVerification(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_already_verified_detail)));
            }
        }
    }

    private void failInitVerification(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_verification_init_failed_title), error);
    }

    //#endregion


    //#region Resend OTP

    /**
     * Resends OTP for an existing verification session:
     * <ol>
     *   <li>Validates ownership and session status</li>
     *   <li>Checks backoff timing and max attempts</li>
     *   <li>Creates new OTP and triggers async email delivery</li>
     * </ol>
     */
    @Transactional
    public EmailOtpResendRes resendOtp(@NotNull CurrentActor actor, @NotNull @Valid EmailOtpResendReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch verification entity
        VerificationEntity verificationEntity = verificationRepo.findByActionId(req.getActionId()).orElse(null);
        if (verificationEntity == null) {
            failResendOtp(HttpError.notFound(ms.get(MIdentityAccess.email_verification_request_not_found_detail)));
        }

        // Validate ownership and status
        verificationHelper.validateOwnership(verificationEntity, actor,
                ms.get(MIdentityAccess.email_verification_init_failed_title),
                ms.get(MIdentityAccess.email_verification_not_yours_detail));

        verificationHelper.validatePendingStatus(verificationEntity,
                ms.get(MIdentityAccess.email_otp_resend_failed_title),
                ms.get(MIdentityAccess.email_otp_request_status_not_pending_detail));

        verificationHelper.checkSessionExpiry(verificationEntity,
                ms.get(MIdentityAccess.email_otp_resend_failed_title),
                ms.get(MIdentityAccess.email_otp_request_expired_detail));

        // Get current OTP count and last OTP creation time
        long currentOtpCount = otpRepo.countByVerificationId(verificationEntity.getVerificationId());
        OtpEntity lastOtp = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verificationEntity.getVerificationId()).orElse(null);
        LocalDateTime lastOtpCreatedAt = lastOtp != null ? lastOtp.getCreatedAt() : LocalDateTime.now();

        // Check if resend is allowed (backoff timing + max attempts)
        ResendCheckResult resendCheck = rateLimitService.checkResendAllowed(
                actor.getFacilityId(),
                verificationEntity.getIntent(),
                currentOtpCount,
                lastOtpCreatedAt
        );

        if (!resendCheck.isAllowed()) {
            if (resendCheck.isMaxExceeded()) {
                failResendOtp(HttpError.badRequest(
                        ms.get(MIdentityAccess.email_otp_resend_max_attempts_detail, resendCheck.getMaxAttempts())
                ));
            } else if (resendCheck.isMustWait()) {
                long secondsRemaining = ChronoUnit.SECONDS.between(LocalDateTime.now(), resendCheck.getNextResendAt());
                String waitTime = dateTimeUtils.formatWaitTime(secondsRemaining);
                failResendOtp(HttpError.badRequest(
                        ms.get(MIdentityAccess.email_otp_resend_must_wait_detail, waitTime)
                ));
            }
        }

        // Mark previous OTP as expired
        verificationHelper.expirePreviousOtp(lastOtp);

        // Create new OTP
        OtpEntity newOtp = verificationHelper.createAndSaveOtp(verificationEntity, actor.getFacilityId());

        // Build notification and schedule after commit
        EmailVerificationDto dto = buildEmailVerificationDto(actor, newOtp.getOtp());
        scheduleOtpNotification(newOtp.getVerificationOtpId(), verificationEntity.getEmail(), dto);

        // Get OTP expiry config for response
        Long otpExpiryMinutes = (long) idaConfigHelper.getEmailVerificationOtpExpiryMinutes(actor.getFacilityId());

        // Prepare response
        EmailOtpResendRes res = new EmailOtpResendRes();
        res.setActionId(verificationEntity.getActionId());
        res.setNextResendAt(LocalDateTime.now().plusSeconds(resendCheck.getNextDelaySeconds()));
        res.setOtpExpiryMinutes(otpExpiryMinutes);

        log.info("OTP resent for actionId={} attempt={}", verificationEntity.getActionId(), resendCheck.getCurrentAttempt());
        return res;
    }

    private void failResendOtp(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_otp_resend_failed_title), error);
    }

    //#endregion


    //#region Verify OTP

    /**
     * Verifies the OTP entered by the user:
     * <ol>
     *   <li>Validates session and ownership</li>
     *   <li>Checks OTP expiry and max attempts</li>
     *   <li>Updates verification status on success</li>
     *   <li>Handles post-verification actions (email update, etc.)</li>
     * </ol>
     */
    @Transactional
    public EmailOtpVerifyRes verifyOtp(@NotNull CurrentActor actor, @NotNull @Valid EmailOtpVerifyReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch verification entity
        VerificationEntity verificationEntity = verificationRepo.findByActionId(req.getActionId()).orElse(null);
        if (verificationEntity == null) {
            failVerifyOtp(HttpError.notFound(ms.get(MIdentityAccess.email_verification_request_not_found_detail)));
        }

        // Validate ownership
        verificationHelper.validateOwnership(verificationEntity, actor,
                ms.get(MIdentityAccess.email_otp_verification_failed_title),
                ms.get(MIdentityAccess.email_verification_not_yours_detail));

        verificationHelper.validatePendingStatus(verificationEntity,
                ms.get(MIdentityAccess.email_otp_verification_failed_title),
                ms.get(MIdentityAccess.email_otp_status_not_pending_detail));

        verificationHelper.checkSessionExpiry(verificationEntity,
                ms.get(MIdentityAccess.email_otp_verification_failed_title),
                ms.get(MIdentityAccess.email_otp_request_expired_detail));

        // Fetch and validate latest OTP
        OtpEntity otpEntity = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verificationEntity.getVerificationId()).orElse(null);
        verificationHelper.validateOtpForVerification(
                otpEntity,
                ms.get(MIdentityAccess.email_otp_verification_failed_title),
                ms.get(MIdentityAccess.email_otp_expired_detail),
                ms.get(MIdentityAccess.email_otp_incorrect_code_detail)
        );

        // Get max attempts config
        int maxAttempts = idaConfigHelper.getEmailVerificationMaxVerifyAttemptsPerOtp(actor.getFacilityId());

        // Check if max attempts already exceeded
        if (otpEntity.getAttempts() >= maxAttempts) {
            otpEntity.setStatus(OtpStatus.FAILED);
            otpRepo.save(otpEntity);
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_max_attempts_exceeded_detail)));
        }

        // Verify OTP
        if (!otpGenerator.verifyOtp(req.getOtp(), otpEntity.getOtp())) {
            otpEntity.setAttempts(otpEntity.getAttempts() + 1);
            int remainingAttempts = maxAttempts - otpEntity.getAttempts();

            if (remainingAttempts <= 0) {
                otpEntity.setStatus(OtpStatus.FAILED);
                otpRepo.save(otpEntity);
                failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_max_attempts_exceeded_detail)));
            } else {
                otpRepo.save(otpEntity);
                failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_incorrect_remaining_detail, remainingAttempts)));
            }
        }

        // OTP verified successfully
        otpEntity.setStatus(OtpStatus.VERIFIED);
        otpEntity.setVerifiedAt(LocalDateTime.now());
        otpRepo.save(otpEntity);

        verificationEntity.setStatus(VerificationStatus.VERIFIED);
        verificationEntity.setVerifiedAt(LocalDateTime.now());
        verificationRepo.save(verificationEntity);

        // Handle post-verification actions
        handlePostVerification(verificationEntity, actor.getType(), actor.getFacilityId(), actor.getActorId());

        // Prepare response
        EmailOtpVerifyRes res = new EmailOtpVerifyRes();
        res.setActionId(verificationEntity.getActionId());
        res.setSuccess(true);

        log.info("Email verification completed for actionId={}", verificationEntity.getActionId());
        return res;
    }

    private void failVerifyOtp(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_otp_verification_failed_title), error);
    }

    private void handlePostVerification(VerificationEntity verificationEntity, UserType userType, Long facilityId, String userId) {
        VerificationIntent intent = verificationEntity.getIntent();
        var userEntityEither = verificationHelper.findUserEntity(userType, facilityId, userId);
        if (userEntityEither.isError()) {
            failVerifyOtp(userEntityEither.getError());
        }
        UserEntity userEntity = userEntityEither.getValue();

        applyVerificationChanges(userEntity, intent, verificationEntity.getEmail());

        // Save with retry for concurrent updates
        try {
            saveUserEntity(userEntity, userType);
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Concurrent update conflict during post-verification for userId={}, retrying...", userId);
            var retryResult = verificationHelper.findUserEntity(userType, facilityId, userId);
            if (retryResult.isError()) {
                failVerifyOtp(retryResult.getError());
            }
            UserEntity freshEntity = retryResult.getValue();
            applyVerificationChanges(freshEntity, intent, verificationEntity.getEmail());
            saveUserEntity(freshEntity, userType);
        }
    }

    //#endregion


    //#region Private Helpers

    /**
     * Builds the EmailVerificationDto for OTP notification.
     * Throws IllegalStateException if the user entity cannot be found.
     */
    private EmailVerificationDto buildEmailVerificationDto(CurrentActor actor, String otp) {
        var userRes = verificationHelper.findUserEntity(actor.getType(), actor.getFacilityId(), actor.getActorId());
        if (userRes.isError()) {
            throw new IllegalStateException("User entity not found for actor: " + actor.getActorId());
        }
        String fullName = userRes.getValue().getFullName();
        int otpExpiryMinutes = idaConfigHelper.getEmailVerificationOtpExpiryMinutes(actor.getFacilityId());

        EmailVerificationDto dto = new EmailVerificationDto();
        dto.setBase(notificationDtoHelper.buildBaseDto(actor.getFacilityId()));
        dto.setFullName(fullName);
        dto.setVerificationCode(otp);
        dto.setExpiresInMinutes(otpExpiryMinutes);
        return dto;
    }

    /**
     * Schedules OTP notification delivery after the current transaction commits.
     */
    private void scheduleOtpNotification(Long otpId, String email, EmailVerificationDto dto) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                sendOtpNotification(otpId, email, dto);
            }
        });
    }

    /**
     * Sends OTP notification via NotificationSender and tracks delivery status.
     * Updates OTP entity delivery status to SUBMITTED → DELIVERED or DELIVERY_FAILED.
     */
    private void sendOtpNotification(Long otpId, String email, EmailVerificationDto dto) {
        OtpEntity otpEntity = otpRepo.findById(otpId).orElse(null);
        if (otpEntity == null) {
            log.error("OTP entity not found for ID: {}. Skipping delivery.", otpId);
            return;
        }

        try {
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.SUBMITTED);
            otpRepo.save(otpEntity);

            NotificationRecipient recipient = new NotificationRecipient();
            recipient.setEmail(email);
            notificationSender.sendNotificationAsync(
                    MessageTemplateKeys.ACCOUNT_SETUP_EMAIL_VERIFICATION,
                    recipient,
                    dto
            );

            otpEntity.setDeliveryStatus(OtpDeliveryStatus.DELIVERED);
            otpRepo.save(otpEntity);
            log.info("Email OTP notification delivered for OTP ID: {}", otpId);
        } catch (Exception e) {
            log.error("Email OTP notification failed for OTP ID: {}", otpId, e);
            otpEntity.setDeliveryStatus(OtpDeliveryStatus.DELIVERY_FAILED);
            otpEntity.setDeliveryFailReason(
                    e.getMessage() != null && e.getMessage().length() > 255
                            ? e.getMessage().substring(0, 255)
                            : e.getMessage()
            );
            otpRepo.save(otpEntity);
        }
    }

    /**
     * Applies email verification changes to the user entity.
     * For UPDATE_EMAIL: sets new email + marks verified.
     * For VERIFY_EMAIL: marks existing email as verified.
     */
    private void applyVerificationChanges(UserEntity userEntity, VerificationIntent intent, String newEmail) {
        if (VerificationIntent.UPDATE_EMAIL.equals(intent)) {
            userEntity.setEmail(newEmail);
        } else if (!VerificationIntent.VERIFY_EMAIL.equals(intent)) {
            throw new UnsupportedOperationException("Verification Intent " + intent + " not supported for email verification");
        }
        userEntity.setIsEmailVerified(true);
        userEntity.setEmailVerifiedAt(LocalDateTime.now());
    }

    /**
     * Saves the user entity via the appropriate repository based on user type.
     */
    private void saveUserEntity(UserEntity userEntity, UserType userType) {
        if (userType.isStaff()) {
            staffRepo.save((StaffEntity) userEntity);
        } else if (userType.isPatient()) {
            patientRepo.save((PatientEntity) userEntity);
        }
    }

    //#endregion

}
