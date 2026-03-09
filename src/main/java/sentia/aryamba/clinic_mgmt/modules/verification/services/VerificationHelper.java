package sentia.aryamba.clinic_mgmt.modules.verification.services;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.VerificationEntityPrerequisite;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.security.services.OtpGenerator;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions.OTPDetailsNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.exceptions.OTPSessionNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.*;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.OtpRepo;
import sentia.aryamba.clinic_mgmt.modules.verification.repo.VerificationRepo;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Shared helper for verification operations.
 * Provides common functionality used by both Email and Phone verification:
 * - Entity creation (Verification, OTP)
 * - Validation checks (ownership, status, expiry)
 * - User lookup across Staff/Patient types
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationHelper {

    private final UIDService uidService;
    private final OtpGenerator otpGenerator;
    private final IDAConfigHelper idaConfigHelper;
    private final VerificationRepo verificationRepo;
    private final OtpRepo otpRepo;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;

    // =========================================================================
    // Entity Creation
    // =========================================================================

    /**
     * Creates a new VerificationEntity with common fields populated.
     * Caller must set channel-specific fields (email/phone) before saving.
     */
    public VerificationEntity createVerificationEntity(
            @NotNull RequestMetadata requestMetadata,
            @NotNull CurrentActor actor,
            @NotNull VerificationIntent intent
    ) {
        VerificationEntity entity = new VerificationEntity();
        
        entity.setActionId(uidService.generateUID());
        entity.setFacilityId(actor.getFacilityId());
        entity.setIntent(intent);
        
        // Set user ID based on type
        if (actor.getType().isStaff()) {
            entity.setStaffId(Long.parseLong(actor.getActorId()));
        } else if (actor.getType().isPatient()) {
            entity.setPatientId(actor.getActorId());
        } else {
            throw new IllegalArgumentException("Unsupported user type: " + actor.getType());
        }
        
        entity.setIpAddress(requestMetadata.getIpAddress());
        entity.setUserAgent(requestMetadata.getUserAgent());
        
        // Set expiry based on verification type
        int sessionExpiryMinutes = intent.isPhoneVerification()
                ? idaConfigHelper.getPhoneVerificationSessionExpiryMinutes(actor.getFacilityId())
                : idaConfigHelper.getEmailVerificationSessionExpiryMinutes(actor.getFacilityId());
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(sessionExpiryMinutes));
        
        return entity;
    }

    /**
     * Creates and saves a new OTP for the given verification session.
     * Returns the saved entity with generated OTP code.
     */
    public OtpEntity createAndSaveOtp(VerificationEntity verification, Long facilityId) {
        String plainOtp = otpGenerator.generateOtp();
        
        int otpExpiryMinutes = verification.getIntent().isPhoneVerification()
                ? idaConfigHelper.getPhoneVerificationOtpExpiryMinutes(facilityId)
                : idaConfigHelper.getEmailVerificationOtpExpiryMinutes(facilityId);

        OtpEntity otpEntity = new OtpEntity();
        otpEntity.setVerificationId(verification.getVerificationId());
        otpEntity.setOtp(plainOtp);
        otpEntity.setOtpExpiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        otpEntity.setStatus(OtpStatus.SENT);
        otpEntity.setDeliveryStatus(OtpDeliveryStatus.PENDING);
        
        return otpRepo.saveAndFlush(otpEntity);
    }

    // =========================================================================
    // Validation Helpers
    // =========================================================================

    /**
     * Validates that the current user owns the verification session.
     * Throws HttpException with 403 Forbidden if not owned.
     */
    public void validateOwnership(VerificationEntity entity, CurrentActor actor, String errorTitle, String errorDetail) {
        boolean isOwner = actor.getType().isStaff()
                ? actor.getActorId().equals(entity.getStaffId().toString())
                : actor.getActorId().equals(entity.getPatientId());

        if (!isOwner) {
            throw HttpException.fromError(errorTitle, HttpError.forbidden(errorDetail));
        }
    }

    /**
     * Validates that the verification is still pending.
     * Throws HttpException with 400 Bad Request if not pending.
     */
    public void validatePendingStatus(VerificationEntity entity, String errorTitle, String errorDetail) {
        if (entity.getStatus() != VerificationStatus.PENDING) {
            throw HttpException.fromError(errorTitle, HttpError.badRequest(errorDetail));
        }
    }

    /**
     * Checks if the verification session has expired.
     * Updates status to EXPIRED and throws if expired.
     */
    public void checkSessionExpiry(VerificationEntity entity, String errorTitle, String errorDetail) {
        if (entity.isRequestExpired()) {
            entity.setStatus(VerificationStatus.EXPIRED);
            verificationRepo.save(entity);
            throw HttpException.fromError(errorTitle, HttpError.badRequest(errorDetail));
        }
    }

    /**
     * Validates OTP for verification attempt.
     * Checks: not null, not expired, status is SENT.
     * Updates status to EXPIRED if OTP has expired.
     */
    public void validateOtpForVerification(OtpEntity otp, String errorTitle, String expiredDetail, String invalidDetail) {
        if (otp == null) {
            throw HttpException.fromError(errorTitle, HttpError.badRequest(invalidDetail));
        }
        
        if (otp.isExpired()) {
            otp.setStatus(OtpStatus.EXPIRED);
            otpRepo.save(otp);
            throw HttpException.fromError(errorTitle, HttpError.badRequest(expiredDetail));
        }
        
        if (!OtpStatus.SENT.equals(otp.getStatus())) {
            throw HttpException.fromError(errorTitle, HttpError.badRequest(invalidDetail));
        }
    }

    // =========================================================================
    // User Lookup
    // =========================================================================

    /**
     * Finds the user entity (Staff or Patient) by type and ID.
     * Returns ResEither with error or user entity.
     */
    public ResEither<HttpError, UserEntity> findUserEntity(UserType userType, Long facilityId, String userId) {
        if (userType.isStaff()) {
            var res = staffHelperService.findActiveSelfEither(facilityId, Long.parseLong(userId));
            if (res.isError()) return ResEither.error(res.getError());
            return ResEither.value(res.getValue());
        } else if (userType.isPatient()) {
            var res = patientHelperService.findActiveSelfEither(facilityId, userId);
            if (res.isError()) return ResEither.error(res.getError());
            return ResEither.value(res.getValue());
        }
        throw new UnsupportedOperationException("User type not supported: " + userType);
    }

    // =========================================================================
    // OTP Lifecycle
    // =========================================================================

    /**
     * Marks the previous OTP as expired if it's still in SENT status.
     * Called before creating a new OTP for resend.
     */
    public void expirePreviousOtp(OtpEntity previousOtp) {
        if (previousOtp != null && OtpStatus.SENT.equals(previousOtp.getStatus())) {
            previousOtp.setStatus(OtpStatus.EXPIRED);
            otpRepo.save(previousOtp);
        }
    }

    public VerificationEntity createEntityWithoutActor(VerificationEntityPrerequisite prerequisite,VerificationIntent intent) {
        VerificationEntity entity = new VerificationEntity();

        entity.setActionId(uidService.generateUID());
        entity.setIntent(intent);
        entity.setFacilityId(prerequisite.getFacilityId());
        // Set user ID based on type
        if (prerequisite.getUserType().isStaff()) {
            entity.setStaffId(prerequisite.getStaffId());
        } else if (prerequisite.getUserType().isPatient()) {
            entity.setPatientId(prerequisite.getPatientId());
        } else {
            throw new IllegalArgumentException("Unsupported user type");
        }
        PhoneOtpChannel channel = null;
        if (prerequisite.getChannelType().name().equalsIgnoreCase(PhoneOtpChannel.SMS.getValue())) {
            channel = PhoneOtpChannel.SMS;
            entity.setPhone(prerequisite.getRecipient());
        } else if (prerequisite.getChannelType().name().equalsIgnoreCase(PhoneOtpChannel.WHATSAPP.getValue())) {
            channel = PhoneOtpChannel.WHATSAPP;
            entity.setPhone(prerequisite.getRecipient());
        } else {
            entity.setEmail(prerequisite.getRecipient());
        }
        entity.setStatus(VerificationStatus.PENDING);
        entity.setIpAddress(prerequisite.getMetadata().getIpAddress());
        entity.setUserAgent(prerequisite.getMetadata().getUserAgent());
        entity.setPhoneOtpChannel(channel);
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(15));
        return verificationRepo.saveAndFlush(entity);
    }

    public void createAndSaveOtp(VerificationEntity verification, VerificationEntityPrerequisite prerequisite) {

        int otpExpiryMinutes = verification.getIntent().isPhoneVerification() ? idaConfigHelper.getPhoneVerificationOtpExpiryMinutes(
                prerequisite.getFacilityId()):idaConfigHelper.getEmailVerificationOtpExpiryMinutes(prerequisite.getFacilityId());

        OtpEntity otpEntity = new OtpEntity();
        otpEntity.setVerificationId(verification.getVerificationId());
        otpEntity.setOtp(prerequisite.getOtp());
        otpEntity.setOtpExpiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        otpEntity.setStatus(OtpStatus.SENT);
        otpEntity.setDeliveryStatus(OtpDeliveryStatus.PENDING);

        otpRepo.saveAndFlush(otpEntity);
    }
    public void updateOtpForResend(VerificationEntity verification, VerificationEntityPrerequisite prerequisite,OtpEntity otpEntity) {

        int otpExpiryMinutes = verification.getIntent().isPhoneVerification() ? idaConfigHelper.getPhoneVerificationOtpExpiryMinutes(
                prerequisite.getFacilityId()):idaConfigHelper.getEmailVerificationOtpExpiryMinutes(prerequisite.getFacilityId());

        otpEntity.setOtp(prerequisite.getOtp());
        otpEntity.setOtpExpiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes));
        otpEntity.setStatus(OtpStatus.SENT);
        otpEntity.setDeliveryStatus(OtpDeliveryStatus.PENDING);
        otpRepo.saveAndFlush(otpEntity);
    }

    public VerificationEntity fetchEntityByActionId(String otpSessionId) {
        Optional<VerificationEntity> optionalEntity = verificationRepo.findByActionId(otpSessionId);
        if (optionalEntity.isEmpty()) {
            throw new OTPSessionNotFoundException();
        }
        return optionalEntity.get();
    }

    public OtpEntity fetchOtpDataByVerificationId(Long verificationId) {
        Optional<OtpEntity> optionalOtpEntity = otpRepo.findFirstByVerificationIdOrderByCreatedAtDesc(verificationId);
        if (optionalOtpEntity.isEmpty()) {
            throw new OTPDetailsNotFoundException();
        }
        return optionalOtpEntity.get();
    }

    @Transactional
    public void updateStatus(VerificationEntity verificationEntity, OtpEntity otpEntity) {
        LocalDateTime now = LocalDateTime.now();
        verificationEntity.setStatus(VerificationStatus.VERIFIED);
        verificationEntity.setVerifiedAt(now);
        verificationRepo.save(verificationEntity);
        otpEntity.setStatus(OtpStatus.VERIFIED);
        otpEntity.setVerifiedAt(now);
        otpRepo.save(otpEntity);
    }
}