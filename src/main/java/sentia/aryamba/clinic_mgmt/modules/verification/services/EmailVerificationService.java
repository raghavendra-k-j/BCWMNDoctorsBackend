package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigurationHelper;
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
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;

import java.time.LocalDateTime;


/**
 * Handles Email Verification process
 * - Initiating verification (sending OTP)
 * - Resending OTP
 * - Verifying OTP
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class EmailVerificationService {

    private final AppMessageSource ms;
    private final UIDService uidService;
    private final OtpGenerator otpGenerator;
    private final IDAConfigurationHelper idaConfigurationHelper;
    private final VerificationRepo verificationRepo;
    private final OtpRepo otpRepo;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final EmailSender emailSender;

    //#region Initiate Verification

    /**
     * Initialized a verification process
     * - Creates a verification record
     * - Sends OTP via email on transaction commit in a separate thread
     */
    @Transactional
    public EmailVerificationInitRes initiateVerification(@NotNull RequestMetadata requestMetadata, @NotNull CurrentActor actor, @NotNull @Valid EmailVerificationInitReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Perform Basic Request Validations
        validateInitReq(actor, req);

        // Perform Rate Limiting
        rateLimitInitRequest(actor, req);

        VerificationEntity verificationEntity = new VerificationEntity();
        OtpEntity otpEntity = new OtpEntity();
        createVerificationEntity(requestMetadata, actor, req, verificationEntity, otpEntity);

        // Prepare Response
        EmailVerificationInitRes res = new EmailVerificationInitRes();
        res.setActionId(verificationEntity.getActionId());
        res.setEmail(verificationEntity.getEmail());
        res.setExpiresAt(verificationEntity.getExpiresAt());
        res.setNextResendAt(LocalDateTime.now().plusSeconds(30));

        // Send OTP Email after transaction commit
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                sendOtpEmail(verificationEntity, otpEntity);
            }
        });

        return res;
    }

    private void createVerificationEntity(@NotNull RequestMetadata requestMetadata, @NotNull CurrentActor actor, @NotNull @Valid EmailVerificationInitReq req, VerificationEntity verificationEntity, OtpEntity otpEntity) {
        // Create Verification Entity
        LocalDateTime now = LocalDateTime.now();
        int sessionExpiryMinutes = idaConfigurationHelper.getEmailOtpExpiryMinutes(actor.getFacilityId());
        int otpExpiryMinutes = idaConfigurationHelper.getEmailOtpExpiryMinutes(actor.getFacilityId());
        LocalDateTime expiresAt = now.plusMinutes(sessionExpiryMinutes);
        LocalDateTime otpExpiresAt = now.plusMinutes(otpExpiryMinutes);
        String plainOtp = otpGenerator.generateOtp();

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

        // Save Verification Entity
        verificationEntity = verificationRepo.saveAndFlush(verificationEntity);

        // Create OTP Entity
        otpEntity.setVerificationId(verificationEntity.getVerificationId());
        otpEntity.setOtp(plainOtp);
        otpEntity.setOtpExpiresAt(otpExpiresAt);

        // Save OTP Entity
        otpEntity = otpRepo.save(otpEntity);
    }

    private void rateLimitInitRequest(CurrentActor actor, EmailVerificationInitReq req) {
        // TODO: Implement rate limiting logic
        return;
    }

    private void validateInitReq(CurrentActor actor, EmailVerificationInitReq req) {
        // Must be email verification intent
        VerificationIntent intent = req.getIntent();
        if (!intent.isEmailVerification()) {
            throw new UnsupportedOperationException("Verification Intent " + intent + " not supported for email verification");
        }

        // Fetch User Entity
        var userRes = findSelf(actor.getType(), actor.getFacilityId(), actor.getId());
        if (userRes.isError()) {
            failInitVerification(userRes.getError());
        }
        UserEntity userEntity = userRes.getValue();
        String currentEmail = userEntity.getEmail();

        // If the Intent is UPDATE_EMAIL, then actor email must be null or different from requested email
        if (VerificationIntent.UPDATE_EMAIL.equals(intent)) {
            String requestedEmail = req.getEmail();
            if (requestedEmail != null && requestedEmail.equalsIgnoreCase(currentEmail)) {
                failInitVerification(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_email_must_be_not_same_as_current_detail)));
            }
        }
        // If the Intent is VERIFY_EMAIL, then actor email must be same as requested email
        else if (VerificationIntent.VERIFY_EMAIL.equals(intent)) {
            // Actor must have an email
            if (currentEmail == null) {
                failInitVerification(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_account_must_have_email_detail)));
            }

            // Requested email must match current email
            String requestedEmail = req.getEmail();
            if (requestedEmail == null || !requestedEmail.equalsIgnoreCase(currentEmail)) {
                failInitVerification(HttpError.badRequest(ms.get(MIdentityAccess.email_must_match_be_same_as_current_email_detail)));
            }

            // No need to verify if already verified
            if (Boolean.TRUE.equals(userEntity.getIsEmailVerified())) {
                failInitVerification(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_already_verified_detail)));
            }
        }
    }


    private void failInitVerification(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_verification_init_failed_title), error);
    }
    //#endregion


    //#region Send OTP Email
    private void sendOtpEmail(VerificationEntity verificationEntity, OtpEntity otpEntity) {
        log.info("Sending verification OTP email for Action ID: {}", verificationEntity.getActionId());

        String subject = "Your Verification Code";
        String body = String.format(
                "Your verification code is: %s\n\nThis code will expire at %s.\n\nIf you did not request this code, please ignore this email.",
                otpEntity.getOtp(),
                otpEntity.getOtpExpiresAt()
        );

        EmailSenderReq emailRequest = new EmailSenderReq();
        emailRequest.setTo(verificationEntity.getEmail());
        emailRequest.setSubject(subject);
        emailRequest.setBody(body);
        emailRequest.setType(EmailType.TEXT);

        var result = emailSender.sendEmail(emailRequest);
        if (result.isSuccess()) {
            log.info("Verification OTP email sent successfully for Action ID: {}", verificationEntity.getActionId());
        } else {
            log.error("Failed to send verification OTP email for Action ID: {}. Error: {}", verificationEntity.getActionId(), result.getMessage());
        }
    }
    //#endregion


    //#region Common Helpers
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


    //#region Resend OTP
    @Transactional
    public EmailOtpResendRes resendOtp(@NotNull CurrentActor actor, @NotNull @Valid EmailOtpResendReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch Verification Entity
        VerificationEntity verificationEntity = verificationRepo.findByActionId(req.getActionId()).orElse(null);
        if (verificationEntity == null) {
            failResendOtp(HttpError.notFound(ms.get(MIdentityAccess.email_verification_request_not_found_detail)));
        }

        // Check if request is expired
        if (verificationEntity.isRequestExpired()) {
            failResendOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_request_expired_detail)));
        }

        // Check Request is in PENDING status
        if (!VerificationStatus.PENDING.equals(verificationEntity.getStatus())) {
            failResendOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_request_status_not_pending_detail)));
        }

        // Create new OTP Entity
        OtpEntity otpEntity = new OtpEntity();
        LocalDateTime now = LocalDateTime.now();
        int otpExpiryMinutes = idaConfigurationHelper.getEmailOtpExpiryMinutes(actor.getFacilityId());
        LocalDateTime otpExpiresAt = now.plusMinutes(otpExpiryMinutes);
        String plainOtp = otpGenerator.generateOtp();
        otpEntity.setVerificationId(verificationEntity.getVerificationId());
        otpEntity.setOtp(plainOtp);
        otpEntity.setOtpExpiresAt(otpExpiresAt);
        otpEntity = otpRepo.save(otpEntity);

        // Send OTP Email after transaction commit
        OtpEntity finalOtpEntity = otpEntity;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                sendOtpEmail(verificationEntity, finalOtpEntity);
            }
        });

        // Prepare Response
        EmailOtpResendRes res = new EmailOtpResendRes();
        res.setActionId(verificationEntity.getActionId());
        res.setNextResendAt(LocalDateTime.now().plusSeconds(30));
        return res;
    }

    private void failResendOtp(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_otp_resend_failed_title), error);
    }
    //#endregion


    //#region Verify OTP
    @Transactional
    public EmailOtpVerifyRes verifyOtp(@NotNull CurrentActor actor, @NotNull @Valid EmailOtpVerifyReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        VerificationEntity verificationEntity = verificationRepo.findByActionId(req.getActionId()).orElse(null);
        if (verificationEntity == null) {
            failVerifyOtp(HttpError.notFound(ms.get(MIdentityAccess.email_verification_request_not_found_detail)));
        }

        // Check if request is expired
        if (verificationEntity.isRequestExpired()) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_request_expired_detail)));
        }

        // Check Request is in PENDING status
        if (!VerificationStatus.PENDING.equals(verificationEntity.getStatus())) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_request_status_not_pending_detail)));
        }

        // Fetch latest OTP Entity for the verification
        OtpEntity otpEntity = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verificationEntity.getVerificationId()).orElse(null);
        if (otpEntity == null) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_incorrect_code_detail)));
        }

        // Check if OTP is expired
        if (otpEntity.isExpired()) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_expired_detail)));
        }

        // Check OTP Status is Sent only
        if (!OtpStatus.SENT.equals(otpEntity.getStatus())) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_incorrect_code_detail)));
        }

        // Verify OTP
        if (!otpGenerator.verifyOtp(req.getOtp(), otpEntity.getOtp())) {
            otpEntity.setAttempts(otpEntity.getAttempts() + 1);
            otpRepo.save(otpEntity);
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_incorrect_code_detail)));
        }

        // Update OTP Entity
        otpEntity.setStatus(OtpStatus.VERIFIED);
        otpEntity.setVerifiedAt(LocalDateTime.now());
        otpRepo.save(otpEntity);

        // Update Verification Entity
        verificationEntity.setStatus(VerificationStatus.VERIFIED);
        verificationEntity.setVerifiedAt(LocalDateTime.now());
        verificationRepo.save(verificationEntity);

        // Handle Post Verification Actions
        handlePostVerification(verificationEntity, actor.getType(), actor.getFacilityId(), actor.getId());

        // Prepare Response
        EmailOtpVerifyRes res = new EmailOtpVerifyRes();
        res.setActionId(verificationEntity.getActionId());
        res.setSuccess(true);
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
        // Save User Entity
        if (userType.isStaff()) {
            staffRepo.save((StaffEntity) userEntity);
        } else if (userType.isPatient()) {
            patientRepo.save((PatientEntity) userEntity);
        }
    }

    //#endregion


}

