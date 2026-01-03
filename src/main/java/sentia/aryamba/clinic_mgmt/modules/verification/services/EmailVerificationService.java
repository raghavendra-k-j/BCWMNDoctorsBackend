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
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


/**
 * Handles Email Verification process:
 * <ul>
 *   <li>Initiating verification (sending OTP)</li>
 *   <li>Resending OTP with backoff timing</li>
 *   <li>Verifying OTP with attempt tracking</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class EmailVerificationService {

    private final AppMessageSource ms;
    private final UIDService uidService;
    private final OtpGenerator otpGenerator;
    private final IDAConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;
    private final OtpRepo otpRepo;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;

    // New services for rate limiting and async email delivery
    private final EmailVerificationRateLimitService rateLimitService;
    private final EmailOtpDeliveryService emailDeliveryService;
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
                actor.getId(),
                req.getIntent()
        );

        // Create verification and OTP entities
        VerificationEntity verificationEntity = new VerificationEntity();
        OtpEntity otpEntity = new OtpEntity();
        createVerificationEntity(requestMetadata, actor, req, verificationEntity, otpEntity);

        // Calculate next resend timing
        long initialDelaySeconds = rateLimitService.getInitialResendDelay(actor.getFacilityId());

        // Prepare Response
        EmailVerificationInitRes res = new EmailVerificationInitRes();
        res.setActionId(verificationEntity.getActionId());
        res.setEmail(verificationEntity.getEmail());
        res.setExpiresAt(verificationEntity.getExpiresAt());
        res.setNextResendAt(LocalDateTime.now().plusSeconds(initialDelaySeconds));

        // Trigger async email delivery after transaction commit
        final Long otpId = otpEntity.getVerificationOtpId();
        final String email = verificationEntity.getEmail();
        final String otp = otpEntity.getOtp();
        final Long facilityId = actor.getFacilityId();

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                emailDeliveryService.sendOtpEmailAsync(otpId, email, otp, facilityId);
            }
        });

        log.info("Email verification initiated for actionId={} email={}", verificationEntity.getActionId(), IdentifierUtil.maskEmail(email));
        return res;
    }

    private void createVerificationEntity(
            @NotNull RequestMetadata requestMetadata,
            @NotNull CurrentActor actor,
            @NotNull @Valid EmailVerificationInitReq req,
            VerificationEntity verificationEntity,
            OtpEntity otpEntity
    ) {
        LocalDateTime now = LocalDateTime.now();
        int sessionExpiryMinutes = idaConfigHelper.getEmailVerificationSessionExpiryMinutes(actor.getFacilityId());
        int otpExpiryMinutes = idaConfigHelper.getEmailVerificationOtpExpiryMinutes(actor.getFacilityId());
        LocalDateTime expiresAt = now.plusMinutes(sessionExpiryMinutes);
        LocalDateTime otpExpiresAt = now.plusMinutes(otpExpiryMinutes);
        String plainOtp = otpGenerator.generateOtp();

        // Set verification entity fields
        verificationEntity.setActionId(uidService.generateUID());
        verificationEntity.setFacilityId(actor.getFacilityId());
        if (actor.getType().isStaff()) {
            verificationEntity.setStaffId(actor.getId());
        } else if (actor.getType().isPatient()) {
            verificationEntity.setPatientId(actor.getId());
        } else {
            throw new UnsupportedOperationException("User Type " + actor.getType() + " not supported for email verification");
        }
        verificationEntity.setIntent(req.getIntent());
        verificationEntity.setEmail(req.getEmail());
        verificationEntity.setExpiresAt(expiresAt);
        verificationEntity.setIpAddress(requestMetadata.getIpAddress());
        verificationEntity.setUserAgent(requestMetadata.getUserAgent());

        // Save verification entity first to get ID
        verificationRepo.saveAndFlush(verificationEntity);

        // Create OTP entity
        otpEntity.setVerificationId(verificationEntity.getVerificationId());
        otpEntity.setOtp(plainOtp);
        otpEntity.setOtpExpiresAt(otpExpiresAt);
        otpEntity.setStatus(OtpStatus.SENT);
        otpEntity.setDeliveryStatus(OtpDeliveryStatus.PENDING);

        // Save OTP entity
        otpRepo.saveAndFlush(otpEntity);
    }

    private void validateInitReq(CurrentActor actor, EmailVerificationInitReq req) {
        VerificationIntent intent = req.getIntent();
        if (!intent.isEmailVerification()) {
            throw new UnsupportedOperationException("Verification Intent " + intent + " not supported for email verification");
        }

        // Fetch user entity
        var userRes = findSelf(actor.getType(), actor.getFacilityId(), actor.getId());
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

        // Validate ownership
        validateOwnership(verificationEntity, actor);

        // Check if session is expired
        if (verificationEntity.isRequestExpired()) {
            failResendOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_request_expired_detail)));
        }

        // Check if session is still pending
        if (!VerificationStatus.PENDING.equals(verificationEntity.getStatus())) {
            failResendOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_request_status_not_pending_detail)));
        }

        // Get current OTP count and last OTP creation time
        long currentOtpCount = otpRepo.countByVerificationId(verificationEntity.getVerificationId());
        OtpEntity lastOtp = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verificationEntity.getVerificationId()).orElse(null);
        LocalDateTime lastOtpCreatedAt = lastOtp != null ? lastOtp.getCreatedAt() : LocalDateTime.now();

        // Check if resend is allowed (backoff timing + max attempts)
        ResendCheckResult resendCheck = rateLimitService.checkResendAllowed(
                actor.getFacilityId(),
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

        // Mark previous OTP as expired if still pending
        if (lastOtp != null && OtpStatus.SENT.equals(lastOtp.getStatus())) {
            lastOtp.setStatus(OtpStatus.EXPIRED);
            otpRepo.save(lastOtp);
        }

        // Create new OTP
        OtpEntity newOtp = new OtpEntity();
        LocalDateTime now = LocalDateTime.now();
        int otpExpiryMinutes = idaConfigHelper.getEmailVerificationOtpExpiryMinutes(actor.getFacilityId());
        LocalDateTime otpExpiresAt = now.plusMinutes(otpExpiryMinutes);
        String plainOtp = otpGenerator.generateOtp();

        newOtp.setVerificationId(verificationEntity.getVerificationId());
        newOtp.setOtp(plainOtp);
        newOtp.setOtpExpiresAt(otpExpiresAt);
        newOtp.setStatus(OtpStatus.SENT);
        newOtp.setDeliveryStatus(OtpDeliveryStatus.PENDING);
        otpRepo.saveAndFlush(newOtp);

        // Trigger async email delivery after commit
        final Long otpId = newOtp.getVerificationOtpId();
        final String email = verificationEntity.getEmail();
        final String otp = newOtp.getOtp();
        final Long facilityId = actor.getFacilityId();

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                emailDeliveryService.sendOtpEmailAsync(otpId, email, otp, facilityId);
            }
        });

        // Prepare response
        EmailOtpResendRes res = new EmailOtpResendRes();
        res.setActionId(verificationEntity.getActionId());
        res.setNextResendAt(now.plusSeconds(resendCheck.getNextDelaySeconds()));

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
        validateOwnership(verificationEntity, actor);

        // Check if session is expired
        if (verificationEntity.isRequestExpired()) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_request_expired_detail)));
        }

        // Check if session is still pending
        if (!VerificationStatus.PENDING.equals(verificationEntity.getStatus())) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_status_not_pending_detail)));
        }

        // Fetch latest OTP
        OtpEntity otpEntity = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verificationEntity.getVerificationId()).orElse(null);
        if (otpEntity == null) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_incorrect_code_detail)));
        }

        // Check OTP expiry
        if (otpEntity.isExpired()) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_expired_detail)));
        }

        // Check OTP status is SENT
        if (!OtpStatus.SENT.equals(otpEntity.getStatus())) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_incorrect_code_detail)));
        }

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
        handlePostVerification(verificationEntity, actor.getType(), actor.getFacilityId(), actor.getId());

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

    private void handlePostVerification(VerificationEntity verificationEntity, UserType userType, Long facilityId, Long userId) {
        VerificationIntent intent = verificationEntity.getIntent();
        var userEntityEither = findSelf(userType, facilityId, userId);
        if (userEntityEither.isError()) {
            failVerifyOtp(userEntityEither.getError());
        }
        UserEntity userEntity = userEntityEither.getValue();

        if (VerificationIntent.VERIFY_EMAIL.equals(intent)) {
            userEntity.setIsEmailVerified(true);
            userEntity.setEmailVerifiedAt(LocalDateTime.now());
        } else if (VerificationIntent.UPDATE_EMAIL.equals(intent)) {
            userEntity.setEmail(verificationEntity.getEmail());
            userEntity.setIsEmailVerified(true);
            userEntity.setEmailVerifiedAt(LocalDateTime.now());
        } else {
            throw new UnsupportedOperationException("Verification Intent " + intent + " not supported for email verification");
        }

        // Save user entity with retry for concurrent updates
        try {
            if (userType.isStaff()) {
                staffRepo.save((StaffEntity) userEntity);
            } else if (userType.isPatient()) {
                patientRepo.save((PatientEntity) userEntity);
            }
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Concurrent update conflict during post-verification for userId={}, retrying...", userId);
            // Retry once by re-fetching and re-applying
            var retryResult = findSelf(userType, facilityId, userId);
            if (retryResult.isError()) {
                failVerifyOtp(retryResult.getError());
            }
            UserEntity freshEntity = retryResult.getValue();
            if (VerificationIntent.UPDATE_EMAIL.equals(intent)) {
                freshEntity.setEmail(verificationEntity.getEmail());
            }
            freshEntity.setIsEmailVerified(true);
            freshEntity.setEmailVerifiedAt(LocalDateTime.now());
            if (userType.isStaff()) {
                staffRepo.save((StaffEntity) freshEntity);
            } else if (userType.isPatient()) {
                patientRepo.save((PatientEntity) freshEntity);
            }
        }
    }

    //#endregion


    //#region Common Helpers

    private void validateOwnership(VerificationEntity verificationEntity, CurrentActor actor) {
        boolean isOwner = false;
        if (actor.getType().isStaff()) {
            isOwner = actor.getId().equals(verificationEntity.getStaffId());
        } else if (actor.getType().isPatient()) {
            isOwner = actor.getId().equals(verificationEntity.getPatientId());
        }

        if (!isOwner) {
            throw HttpException.fromError(
                    ms.get(MIdentityAccess.email_verification_init_failed_title),
                    HttpError.forbidden(ms.get(MIdentityAccess.email_verification_not_yours_detail))
            );
        }
    }

    private ResEither<HttpError, UserEntity> findSelf(UserType userType, Long facilityId, Long userId) {
        if (userType.isStaff()) {
            var res = staffHelperService.findActiveSelfEither(facilityId, userId);
            if (res.isError()) return ResEither.error(res.getError());
            return ResEither.value(res.getValue());
        } else if (userType.isPatient()) {
            var res = patientHelperService.findActiveSelfEither(facilityId, userId);
            if (res.isError()) return ResEither.error(res.getError());
            return ResEither.value(res.getValue());
        } else {
            throw new UnsupportedOperationException("User Type " + userType + " not supported");
        }
    }

    //#endregion
}
