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
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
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
 * Phone Verification Service.
 * Handles the complete phone verification flow:
 * - Initiate: Send OTP via SMS or WhatsApp
 * - Resend: Resend OTP with rate limiting, backoff, and optional channel change
 * - Verify: Validate OTP and update user's phone verification status
 * Works with VerificationHelper for common operations
 * and PhoneOtpDeliveryService for async SMS/WhatsApp delivery.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class PhoneVerificationService {

    private final AppMessageSource ms;
    private final OtpGenerator otpGenerator;
    private final IDAConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;
    private final OtpRepo otpRepo;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final DateTimeUtils dateTimeUtils;

    private final VerificationRateLimitService rateLimitService;
    private final PhoneOtpDeliveryService phoneDeliveryService;
    private final VerificationHelper verificationHelper;


    //#region Initiate Verification

    @Transactional
    public PhoneVerificationInitRes initiateVerification(
            @NotNull RequestMetadata requestMetadata,
            @NotNull CurrentActor actor,
            @Valid PhoneVerificationInitReq req
    ) {
        StringTrimmer.trimAllStringsToNull(req);
        String phone = req.getPhone();
        VerificationIntent intent = req.getIntent();
        PhoneOtpChannel channel = req.getChannel() != null ? req.getChannel() : PhoneOtpChannel.SMS;
        Long facilityId = actor.getFacilityId();

        // Validate intent
        if (!intent.isPhoneVerification()) {
            failInitiate(HttpError.badRequest("Invalid intent for phone verification"));
        }

        // Validate phone
        validatePhone(phone, intent, actor);

        // Check rate limit
        rateLimitService.checkInitiateRateLimit(facilityId, actor.getType(), actor.getActorId(), intent);

        // Create verification and OTP entities
        VerificationEntity verificationEntity = verificationHelper.createVerificationEntity(requestMetadata, actor, intent);
        verificationEntity.setPhone(phone);
        verificationEntity.setPhoneOtpChannel(channel);
        verificationRepo.saveAndFlush(verificationEntity);

        OtpEntity otpEntity = verificationHelper.createAndSaveOtp(verificationEntity, facilityId);

        // Prepare response
        PhoneVerificationInitRes res = new PhoneVerificationInitRes();
        res.setActionId(verificationEntity.getActionId());
        res.setPhone(IdentifierUtil.maskPhone(phone));
        res.setChannel(channel);
        res.setExpiresAt(verificationEntity.getExpiresAt());
        res.setNextResendAt(otpEntity.getCreatedAt().plusSeconds(
                idaConfigHelper.getPhoneVerificationBackoffPolicy(facilityId).getFixedIntervalSeconds()
        ));

        // Schedule async OTP delivery after transaction commits
        final Long otpId = otpEntity.getVerificationOtpId();
        final String otp = otpEntity.getOtp();

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                phoneDeliveryService.sendOtpAsync(otpId, phone, otp, channel, facilityId);
            }
        });

        log.info("Phone verification initiated for actionId={} phone={}", verificationEntity.getActionId(), IdentifierUtil.maskPhone(phone));
        return res;
    }



    private void validatePhone(String phone, VerificationIntent intent, CurrentActor actor) {
        if (actor.getType().isStaff()) {
            var staffRes = verificationHelper.findUserEntity(actor.getType(), actor.getFacilityId(), actor.getActorId());
            if (staffRes.isError()) {
                failInitiate(staffRes.getError());
            }
            StaffEntity staff = (StaffEntity) staffRes.getValue();

            if (intent == VerificationIntent.VERIFY_PHONE) {
                if (staff.getPhone() == null || staff.getPhone().isBlank()) {
                    failInitiate(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_verification_account_must_have_phone_detail)
                    ));
                }
                if (!phone.equals(staff.getPhone())) {
                    failInitiate(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_must_match_current_phone_detail)
                    ));
                }
                if (Boolean.TRUE.equals(staff.getIsPhoneVerified())) {
                    failInitiate(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_verification_already_verified_detail)
                    ));
                }
            } else if (intent == VerificationIntent.UPDATE_PHONE) {
                if (phone.equals(staff.getPhone())) {
                    failInitiate(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_verification_phone_must_not_be_same_as_current_detail)
                    ));
                }
            }
        } else if (actor.getType().isPatient()) {
            var patientRes = verificationHelper.findUserEntity(actor.getType(), actor.getFacilityId(), actor.getActorId());
            if (patientRes.isError()) {
                failInitiate(patientRes.getError());
            }
            PatientEntity patient = (PatientEntity) patientRes.getValue();

            if (intent == VerificationIntent.VERIFY_PHONE) {
                if (patient.getPhone() == null || patient.getPhone().isBlank()) {
                    failInitiate(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_verification_account_must_have_phone_detail)
                    ));
                }
                if (!phone.equals(patient.getPhone())) {
                    failInitiate(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_must_match_current_phone_detail)
                    ));
                }
                if (Boolean.TRUE.equals(patient.getIsPhoneVerified())) {
                    failInitiate(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_verification_already_verified_detail)
                    ));
                }
            } else if (intent == VerificationIntent.UPDATE_PHONE) {
                if (phone.equals(patient.getPhone())) {
                    failInitiate(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_verification_phone_must_not_be_same_as_current_detail)
                    ));
                }
            }
        }
    }

    private void failInitiate(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.phone_verification_init_failed_title), error);
    }

    //#endregion


    //#region Resend OTP

    @Transactional
    public PhoneOtpResendRes resendOtp(@NotNull CurrentActor actor, @Valid PhoneOtpResendReq req) {
        StringTrimmer.trimAllStringsToNull(req);
        String actionId = req.getActionId();
        Long facilityId = actor.getFacilityId();

        VerificationEntity verificationEntity = verificationRepo.findByActionId(actionId).orElse(null);
        if (verificationEntity == null) {
            failResendOtp(HttpError.notFound(
                    ms.get(MIdentityAccess.phone_verification_request_not_found_detail)
            ));
        }

        // Validate ownership and status
        verificationHelper.validateOwnership(verificationEntity, actor,
                ms.get(MIdentityAccess.phone_verification_init_failed_title),
                ms.get(MIdentityAccess.phone_verification_not_yours_detail));

        verificationHelper.validatePendingStatus(verificationEntity,
                ms.get(MIdentityAccess.phone_otp_resend_failed_title),
                ms.get(MIdentityAccess.phone_otp_request_status_not_pending_detail));

        verificationHelper.checkSessionExpiry(verificationEntity,
                ms.get(MIdentityAccess.phone_otp_resend_failed_title),
                ms.get(MIdentityAccess.phone_otp_request_expired_detail));

        // Check resend timing
        long currentOtpCount = otpRepo.countByVerificationId(verificationEntity.getVerificationId());
        OtpEntity lastOtp = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verificationEntity.getVerificationId()).orElse(null);

        if (lastOtp != null) {
            ResendCheckResult resendCheck = rateLimitService.checkResendAllowed(facilityId, verificationEntity.getIntent(), currentOtpCount, lastOtp.getCreatedAt());

            if (!resendCheck.isAllowed()) {
                if (resendCheck.isMaxExceeded()) {
                    failResendOtp(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_otp_resend_max_attempts_detail, resendCheck.getMaxAttempts())
                    ));
                } else if (resendCheck.isMustWait()) {
                    long secondsRemaining = ChronoUnit.SECONDS.between(LocalDateTime.now(), resendCheck.getNextResendAt());
                    String waitTime = dateTimeUtils.formatWaitTime(secondsRemaining);
                    failResendOtp(HttpError.badRequest(
                            ms.get(MIdentityAccess.phone_otp_resend_must_wait_detail, waitTime)
                    ));
                }
            }
        }

        // Update channel if requested
        PhoneOtpChannel channel = req.getChannel() != null ? req.getChannel() : verificationEntity.getPhoneOtpChannel();
        verificationEntity.setPhoneOtpChannel(channel);
        verificationRepo.save(verificationEntity);

        // Create new OTP
        OtpEntity newOtp = verificationHelper.createAndSaveOtp(verificationEntity, facilityId);

        // Prepare response
        PhoneOtpResendRes res = new PhoneOtpResendRes();
        res.setActionId(verificationEntity.getActionId());
        res.setChannel(channel);
        res.setNextResendAt(newOtp.getCreatedAt().plusSeconds(
                rateLimitService.calculateNextResendDelay(
                        (int) (currentOtpCount + 1),
                        idaConfigHelper.getPhoneVerificationBackoffPolicy(facilityId)
                )
        ));

        // Schedule async delivery
        final Long otpId = newOtp.getVerificationOtpId();
        final String phone = verificationEntity.getPhone();

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                phoneDeliveryService.sendOtpAsync(otpId, phone, newOtp.getOtp(), channel, facilityId);
            }
        });

        log.info("Phone OTP resent for actionId={}", actionId);
        return res;
    }

    private void failResendOtp(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.phone_otp_resend_failed_title), error);
    }

    //#endregion


    //#region Verify OTP

    @Transactional
    public PhoneOtpVerifyRes verifyOtp(@NotNull CurrentActor actor, @Valid PhoneOtpVerifyReq req) {
        StringTrimmer.trimAllStringsToNull(req);
        String actionId = req.getActionId();
        String enteredOtp = req.getOtp();
        Long facilityId = actor.getFacilityId();

        VerificationEntity verificationEntity = verificationRepo.findByActionId(actionId).orElse(null);
        if (verificationEntity == null) {
            failVerifyOtp(HttpError.notFound(
                    ms.get(MIdentityAccess.phone_verification_request_not_found_detail)
            ));
        }

        verificationHelper.validateOwnership(verificationEntity, actor,
                ms.get(MIdentityAccess.phone_otp_verification_failed_title),
                ms.get(MIdentityAccess.phone_verification_not_yours_detail));

        verificationHelper.validatePendingStatus(verificationEntity,
                ms.get(MIdentityAccess.phone_otp_verification_failed_title),
                ms.get(MIdentityAccess.phone_otp_status_not_pending_detail));

        verificationHelper.checkSessionExpiry(verificationEntity,
                ms.get(MIdentityAccess.phone_otp_verification_failed_title),
                ms.get(MIdentityAccess.phone_otp_request_expired_detail));

        // Fetch and validate latest OTP
        OtpEntity otpEntity = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verificationEntity.getVerificationId()).orElse(null);
        verificationHelper.validateOtpForVerification(
                otpEntity,
                ms.get(MIdentityAccess.phone_otp_verification_failed_title),
                ms.get(MIdentityAccess.phone_otp_expired_detail),
                ms.get(MIdentityAccess.phone_otp_request_expired_detail)
        );

        // Verify OTP
        boolean isValid = otpGenerator.verifyOtp(enteredOtp, otpEntity.getOtp());
        if (!isValid) {
            int maxAttempts = idaConfigHelper.getPhoneVerificationMaxVerifyAttemptsPerOtp(facilityId);
            otpEntity.setAttempts(otpEntity.getAttempts() + 1);

            if (otpEntity.getAttempts() >= maxAttempts) {
                otpEntity.setStatus(OtpStatus.FAILED);
                otpRepo.save(otpEntity);
                failVerifyOtp(HttpError.badRequest(
                        ms.get(MIdentityAccess.phone_otp_max_attempts_exceeded_detail)
                ));
            }

            otpRepo.save(otpEntity);
            int remaining = maxAttempts - otpEntity.getAttempts();
            failVerifyOtp(HttpError.badRequest(
                    ms.get(MIdentityAccess.phone_otp_incorrect_remaining_detail, remaining)
            ));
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
        PhoneOtpVerifyRes res = new PhoneOtpVerifyRes();
        res.setActionId(verificationEntity.getActionId());
        res.setSuccess(true);

        log.info("Phone verification completed for actionId={}", verificationEntity.getActionId());
        return res;
    }

    private void failVerifyOtp(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.phone_otp_verification_failed_title), error);
    }

    private void handlePostVerification(VerificationEntity verificationEntity, UserType userType, Long facilityId, String userId) {
        VerificationIntent intent = verificationEntity.getIntent();

        if (userType.isStaff()) {
            var staffRes = verificationHelper.findUserEntity(UserType.STAFF, facilityId, userId);
            if (staffRes.isError()) {
                failVerifyOtp(staffRes.getError());
            }
            StaffEntity staff = (StaffEntity) staffRes.getValue();

            if (VerificationIntent.VERIFY_PHONE.equals(intent)) {
                staff.setIsPhoneVerified(true);
                staff.setPhoneVerifiedAt(LocalDateTime.now());
            } else if (VerificationIntent.UPDATE_PHONE.equals(intent)) {
                staff.setPhone(verificationEntity.getPhone());
                staff.setIsPhoneVerified(true);
                staff.setPhoneVerifiedAt(LocalDateTime.now());
            }

            saveStaffWithRetry(staff, verificationEntity, intent, facilityId, userId);
        } else if (userType.isPatient()) {
            var patientRes = verificationHelper.findUserEntity(UserType.PATIENT, facilityId, userId);
            if (patientRes.isError()) {
                failVerifyOtp(patientRes.getError());
            }
            PatientEntity patient = (PatientEntity) patientRes.getValue();

            if (VerificationIntent.VERIFY_PHONE.equals(intent)) {
                patient.setIsPhoneVerified(true);
                patient.setPhoneVerifiedAt(LocalDateTime.now());
            } else if (VerificationIntent.UPDATE_PHONE.equals(intent)) {
                patient.setPhone(verificationEntity.getPhone());
                patient.setIsPhoneVerified(true);
                patient.setPhoneVerifiedAt(LocalDateTime.now());
            }

            savePatientWithRetry(patient, verificationEntity, intent, facilityId, userId);
        }
    }

    private void saveStaffWithRetry(StaffEntity staff, VerificationEntity verificationEntity, VerificationIntent intent, Long facilityId, String userId) {
        try {
            staffRepo.save(staff);
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Concurrent update conflict during post-verification for staffId={}, retrying...", userId);
            var retryResult = staffHelperService.findActiveSelfEither(facilityId, Long.parseLong(userId));
            if (retryResult.isError()) {
                failVerifyOtp(retryResult.getError());
            }
            StaffEntity freshStaff = retryResult.getValue();
            if (VerificationIntent.UPDATE_PHONE.equals(intent)) {
                freshStaff.setPhone(verificationEntity.getPhone());
            }
            freshStaff.setIsPhoneVerified(true);
            freshStaff.setPhoneVerifiedAt(LocalDateTime.now());
            staffRepo.save(freshStaff);
        }
    }

    private void savePatientWithRetry(PatientEntity patient, VerificationEntity verificationEntity, VerificationIntent intent, Long facilityId, String userId) {
        try {
            patientRepo.save(patient);
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Concurrent update conflict during post-verification for patientId={}, retrying...", userId);
            var retryResult = patientHelperService.findActiveSelfEither(facilityId, userId);
            if (retryResult.isError()) {
                failVerifyOtp(retryResult.getError());
            }
            PatientEntity freshPatient = retryResult.getValue();
            if (VerificationIntent.UPDATE_PHONE.equals(intent)) {
                freshPatient.setPhone(verificationEntity.getPhone());
            }
            freshPatient.setIsPhoneVerified(true);
            freshPatient.setPhoneVerifiedAt(LocalDateTime.now());
            patientRepo.save(freshPatient);
        }
    }


}
