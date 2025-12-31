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
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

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
    private final IdentityAccessConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;

    /**
     * Initialized a verification process
     * - Creates a verification record
     * - Sends OTP via email or phone on transaction commit in a separate thread
     */
    @Transactional
    public EmailVerificationInitRes initiateVerification(@NotNull RequestMetadata requestMetadata, @NotNull CurrentActor actor, @NotNull @Valid EmailVerificationInitReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // TODO: Rate Limiting
        // TODO: Check Existing Valid OTPs and Reuse if applicable
        // TODO: Check if Email already verified for certain intents

        // Ensure Intent is for Email Verification
        VerificationIntent intent = req.getIntent();
        if (!intent.isEmailVerification()) {
            throw new UnsupportedOperationException("Verification Intent " + intent + " not supported for email verification");
        }

        // Create Verification Entity
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(idaConfigHelper.getEmailOtpExpiryMinutes(actor.getFacilityId()));
        String plainOtp = otpGenerator.generateOtp();

        VerificationEntity verificationEntity = new VerificationEntity();
        verificationEntity.setActionId(uidService.generateUID());
        verificationEntity.setFacilityId(actor.getFacilityId());
        if (actor.getType().isStaff()) {
            verificationEntity.setStaffId(actor.getId());
        } else if (actor.getType().isPatient()) {
            verificationEntity.setPatientId(actor.getId());
        } else {
            throw new UnsupportedOperationException("User Type " + actor.getType() + " not supported for email verification");
        }
        verificationEntity.setIntent(intent);
        verificationEntity.setEmail(req.getEmail());
        verificationEntity.setCode(plainOtp);
        verificationEntity.setExpiresAt(expiresAt);
        verificationEntity.setIpAddress(requestMetadata.getIpAddress());
        verificationEntity.setUserAgent(requestMetadata.getUserAgent());

        // Save Verification Entity
        verificationRepo.save(verificationEntity);

        // Prepare Response
        EmailVerificationInitRes res = new EmailVerificationInitRes();
        res.setActionId(verificationEntity.getActionId());
        res.setEmail(verificationEntity.getEmail());
        res.setExpiresAt(verificationEntity.getExpiresAt());

        // Send OTP Email after transaction commit
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                sendOtpEmail(verificationEntity);
            }
        });

        return res;
    }


    private void failInitVerification(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_verification_init_failed_title), error);
    }

    private void sendOtpEmail(VerificationEntity verificationEntity) {
        log.debug("Sending verification OTP email for Action ID: {}", verificationEntity.getActionId());
        log.debug("Email OTP: {}", verificationEntity.getCode());
    }


    //#region Verify OTP
    public EmailOtpVerifyRes verifyOtp(@NotNull CurrentActor actor, @NotNull @Valid EmailOtpVerifyReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch Verification Entity
        VerificationEntity verificationEntity = verificationRepo.findByActionId(req.getActionId()).orElse(null);
        if (verificationEntity == null) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_request_not_found_detail)));
        }

        // Validate Ownership
        if (actor.getType().isStaff()) {
            if (!actor.getId().equals(verificationEntity.getStaffId())) {
                failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_request_not_found_detail)));
            }
        } else if (actor.getType().isPatient()) {
            if (!actor.getId().equals(verificationEntity.getPatientId())) {
                failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_verification_request_not_found_detail)));
            }
        } else {
            throw new UnsupportedOperationException("User Type " + actor.getType() + " not supported for email verification");
        }


        // Validate Status
        if (!VerificationStatus.PENDING.equals(verificationEntity.getStatus())) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_status_not_pending_detail)));
        }

        // Validate Expiry
        if (verificationEntity.isExpired()) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_expired_detail)));
        }

        // Verify OTP
        if (!verificationEntity.getCode().equals(req.getOtp())) {
            failVerifyOtp(HttpError.badRequest(ms.get(MIdentityAccess.email_otp_incorrect_code_detail)));
        }

        // Update Verification Status
        verificationEntity.setStatus(VerificationStatus.VERIFIED);
        verificationRepo.save(verificationEntity);

        // Prepare Response
        EmailOtpVerifyRes res = new EmailOtpVerifyRes();
        res.setSuccess(true);
        return res;
    }


    private void failVerifyOtp(HttpError error) {
        throw HttpException.fromError(ms.get(MIdentityAccess.email_otp_verification_failed_title), error);
    }

    //#endregion

}
