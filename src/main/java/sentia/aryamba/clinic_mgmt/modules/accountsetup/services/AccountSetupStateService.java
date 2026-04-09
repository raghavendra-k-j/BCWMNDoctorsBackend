package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupAlreadyCompletedException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupEntityExpiredException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupEntityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationStepState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRepo;

import sentia.aryamba.clinic_mgmt.modules.otpsession.models.OtpSessionAndCurrentOtp;
import sentia.aryamba.clinic_mgmt.modules.otpsession.models.OtpSessionData;
import sentia.aryamba.clinic_mgmt.modules.otpsession.services.OtpSessionFetchHelper;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupStateService {

    private final AccountSetupRepo accountSetupRepo;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final RoleRepo roleRepo;
    private final AccountSetupConfigHelper accountSetupConfigHelper;
    private final AccountSetupVerificationIdentifierPolicyService accountSetupVerificationIdentifierPolicyService;
    private final OtpSessionFetchHelper otpSessionFetchHelper;

    //#region Get Active Account Setup Entity

    /**
     * Loads an active, non-expired account setup entity.
     *
     * @throws AccountSetupEntityNotFoundException if not found
     * @throws AccountSetupEntityExpiredException  if inactive or expired
     *                                             Code Review: COMPLETED
     */
    public AccountSetupEntity requireActiveAccountSetupEntity(@NotBlank String accountSetupId) {
        AccountSetupEntity entity = accountSetupRepo
                .findById(accountSetupId)
                .orElseThrow(AccountSetupEntityNotFoundException::new);

        if (entity.isNotActiveOrExpiredNow()) {
            throw new AccountSetupEntityExpiredException(entity.getUserType());
        }
        return entity;
    }

    //#endregion


    //#region Get Current Step

    /**
     * Returns the current setup step for the given session.
     * Code Review: COMPLETED
     */
    public AccountSetupStep getCurrentAccountStep(@NotBlank String accountSetupId) {
        return computeCurrentStep(requireActiveAccountSetupEntity(accountSetupId));
    }

    /**
     * Computes the current setup step from raw field values.
     *
     * <p>Step order: PRIMARY_VERIFICATION → SECONDARY_VERIFICATION → PASSWORD_SETUP
     * → DOCTOR_PROFILE_SETUP (STAFF + DOCTOR only) → COMPLETED
     * <p>
     * Code Review: COMPLETED
     *
     * @param mustVerifyEmail true if email must be verified (not just skipped) to advance
     * @param mustVerifyPhone true if phone must be verified (not just skipped) to advance
     * @throws IllegalArgumentException if the userType/roleType combination is invalid
     */
    private AccountSetupStep getCurrentAccountStep(
            UserType userType,
            RoleType roleType,
            VerificationMode primaryVerificationMode,
            LocalDateTime emailVerifiedAt,
            LocalDateTime emailVerificationSkippedAt,
            LocalDateTime phoneVerifiedAt,
            LocalDateTime phoneVerificationSkippedAt,
            LocalDateTime passwordSetupCompletedAt,
            LocalDateTime doctorProfileSetupCompletedAt,
            boolean mustVerifyEmail,
            boolean mustVerifyPhone
    ) {
        boolean isEmailVerified = emailVerifiedAt != null;
        boolean isPhoneVerified = phoneVerifiedAt != null;
        boolean isEmailProcessed = mustVerifyEmail ? isEmailVerified : (isEmailVerified || emailVerificationSkippedAt != null);
        boolean isPhoneProcessed = mustVerifyPhone ? isPhoneVerified : (isPhoneVerified || phoneVerificationSkippedAt != null);

        switch (primaryVerificationMode) {
            case EMAIL -> {
                if (!isEmailVerified) return AccountSetupStep.PRIMARY_VERIFICATION;
                if (!isPhoneProcessed) return AccountSetupStep.SECONDARY_VERIFICATION;
            }
            case PHONE -> {
                if (!isPhoneVerified) return AccountSetupStep.PRIMARY_VERIFICATION;
                if (!isEmailProcessed) return AccountSetupStep.SECONDARY_VERIFICATION;
            }
            default ->
                    throw new IllegalArgumentException("Invalid primary verification mode: " + primaryVerificationMode);
        }

        if (passwordSetupCompletedAt == null) return AccountSetupStep.PASSWORD_SETUP;

        if (UserType.PATIENT.equals(userType) && roleType != null) {
            throw new IllegalArgumentException("roleType must be null for PATIENT users");
        }
        if (UserType.STAFF.equals(userType)) {
            if (roleType == null) throw new IllegalStateException("roleType must not be null for STAFF users");
            if (RoleType.DOCTOR.equals(roleType) && doctorProfileSetupCompletedAt == null) {
                return AccountSetupStep.DOCTOR_PROFILE_SETUP;
            }
        }

        return AccountSetupStep.COMPLETED;
    }

    /**
     * Unpacks entity fields and delegates to the raw {@code getCurrentAccountStep} overload.
     * Code Review: COMPLETED
     */
    private AccountSetupStep computeCurrentStep(AccountSetupEntity entity) {
        return getCurrentAccountStep(
                entity.getUserType(),
                getRoleType(entity.getUserType(), entity.getUserId()),
                entity.getPrimaryVerificationMode(),
                entity.getEmailVerifiedAt(),
                entity.getEmailVerificationSkippedAt(),
                entity.getPhoneVerifiedAt(),
                entity.getPhoneVerificationSkippedAt(),
                entity.getPasswordSetupCompletedAt(),
                entity.getDoctorProfileSetupCompletedAt(),
                getMustVerifyEmail(entity.getUserType(), entity.getFacilityId()),
                getMustVerifyPhone(entity.getUserType(), entity.getFacilityId())
        );
    }

    //#endregion


    //#region Get Current State with Verification Payload

    /**
     * Returns the current setup state for the given session, including verification-step
     * payload when the current step is PRIMARY or SECONDARY verification.
     *
     * @throws AccountSetupAlreadyCompletedException if setup was already completed
     */
    public AccountSetupState getCurrentState(@NotBlank String accountSetupId) {
        AccountSetupEntity entity = requireActiveAccountSetupEntity(accountSetupId);

        if (isAccountSetupCompleted(entity)) {
            throw new AccountSetupAlreadyCompletedException(entity.getUserType());
        }

        AccountSetupStep currentStep = computeCurrentStep(entity);

        VerificationStepState verificationStepState = currentStep.isVerificationStep()
                ? buildVerificationStepState(currentStep, entity)
                : null;

        return new AccountSetupState(
                entity.getAccountSetupId(),
                currentStep,
                entity.getUserType(),
                entity.getUserId(),
                verificationStepState
        );
    }

    //#endregion


    //#region Verification Step State

    /**
     * Builds the full verification step payload for PRIMARY or SECONDARY step.
     */
    private VerificationStepState buildVerificationStepState(
            AccountSetupStep currentStep,
            AccountSetupEntity entity
    ) {
        if (!currentStep.isVerificationStep()) {
            throw new IllegalArgumentException("Unsupported verification step: " + currentStep);
        }

        VerificationMode mode = resolveVerificationMode(currentStep, entity.getPrimaryVerificationMode());

        String identifier = VerificationMode.EMAIL.equals(mode) ? entity.getEmail() : entity.getPhone();
        String maskedIdentifier = StringUtils.isBlank(identifier) ? null
                : VerificationMode.EMAIL.equals(mode) ? IdentifierUtil.maskEmail(identifier) : IdentifierUtil.maskPhone(identifier);

        String otpSessionId = VerificationMode.EMAIL.equals(mode)
                ? entity.getCurrentEmailVerificationSessionId()
                : entity.getCurrentPhoneVerificationSessionId();

        OtpSessionAndCurrentOtp otpData = StringUtils.isBlank(otpSessionId) ? null
                : otpSessionFetchHelper.fetchNotExpiredOtpSessionAndCurrentOtp(otpSessionId);

        VerificationStepState state = new VerificationStepState();
        state.setVerificationMode(mode);
        state.setMaskedIdentifier(maskedIdentifier);
        state.setMustVerify(resolveMustVerifyContact(currentStep, entity.getUserType(), mode, entity.getFacilityId()));
        state.setCanEditIdentifier(
                accountSetupVerificationIdentifierPolicyService.canEditIdentifier(entity, currentStep, mode)
        );
        state.setOtpSessionData(buildOtpSessionData(otpData, entity.getFacilityId()));
        return state;
    }

    /**
     * Builds OTP session data with resend cooldown and expiry minutes. Returns null if no session.
     */
    private OtpSessionData buildOtpSessionData(OtpSessionAndCurrentOtp otpSessionAndCurrentOtp, Long facilityId) {
        if (otpSessionAndCurrentOtp == null) {
            return null;
        }
        LocalDateTime createdAt = otpSessionAndCurrentOtp.otpCode().getCreatedAt();
        LocalDateTime expiresAt = otpSessionAndCurrentOtp.otpCode().getExpiresAt();
        
        int expiryMinutes = otpSessionAndCurrentOtp.otpCode().getExpiryMinutes() != null
                ? otpSessionAndCurrentOtp.otpCode().getExpiryMinutes()
                : (createdAt != null && expiresAt != null)
                        ? (int) Math.max(0, Math.round(Duration.between(createdAt, expiresAt).toMillis() / 60000.0))
                        : 0;

        LocalDateTime nextResendAt = createdAt != null
                ? createdAt.plusSeconds(accountSetupConfigHelper.getOtpResendCooldownSeconds(facilityId))
                : LocalDateTime.now().plusSeconds(accountSetupConfigHelper.getOtpResendCooldownSeconds(facilityId));

        return new OtpSessionData(
                otpSessionAndCurrentOtp.otpSession().getOtpSessionId(),
                otpSessionAndCurrentOtp.otpSession().getOtpDeliveryChannel(),
                nextResendAt,
                expiryMinutes
        );
    }

    //#endregion


    //#region Verification Mode Resolution

    /**
     * Resolves the secondary verification mode based on the primary mode.
     * The secondary mode is always the opposite of the primary mode (EMAIL vs. PHONE).
     */
    public VerificationMode getSecondaryVerificationMode(VerificationMode primaryMode) {
        return switch (primaryMode) {
            case EMAIL -> VerificationMode.PHONE;
            case PHONE -> VerificationMode.EMAIL;
            default -> throw new IllegalArgumentException("Invalid primary verification mode: " + primaryMode);
        };
    }

    /**
     * Returns the verification mode for the current step (primary mode, or its opposite for secondary).
     */
    private VerificationMode resolveVerificationMode(AccountSetupStep currentStep, VerificationMode primaryMode) {
        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(currentStep)) return primaryMode;
        return getSecondaryVerificationMode(primaryMode);
    }
    //#endregion


    //#region Must-Verify Resolution

    /**
     * Returns whether verification is required (vs. skippable) for the current step.
     * Primary verification always requires it; secondary depends on facility config.
     */
    private boolean resolveMustVerifyContact(
            AccountSetupStep currentStep,
            UserType userType,
            VerificationMode mode,
            Long facilityId
    ) {
        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(currentStep)) return true;
        return VerificationMode.EMAIL.equals(mode)
                ? getMustVerifyEmail(userType, facilityId)
                : getMustVerifyPhone(userType, facilityId);
    }

    /**
     * Returns whether email verification is mandatory for the given user type and facility.
     */
    public boolean getMustVerifyEmail(@NotNull UserType userType, @NotNull Long facilityId) {
        return switch (userType) {
            case STAFF -> accountSetupConfigHelper.getStaffMustVerifyEmail(facilityId);
            case PATIENT -> accountSetupConfigHelper.getPatientMustVerifyEmail(facilityId);
            default -> throw new IllegalArgumentException("Unsupported user type: " + userType);
        };
    }

    /**
     * Returns whether phone verification is mandatory for the given user type and facility.
     */
    public boolean getMustVerifyPhone(@NotNull UserType userType, @NotNull Long facilityId) {
        return switch (userType) {
            case STAFF -> accountSetupConfigHelper.getStaffMustVerifyPhone(facilityId);
            case PATIENT -> accountSetupConfigHelper.getPatientMustVerifyPhone(facilityId);
            default -> throw new IllegalArgumentException("Unsupported user type: " + userType);
        };
    }

    //#endregion


    //#region Entity & Role Helpers

    /**
     * Returns true if the staff or patient entity has already completed account setup.
     */
    private boolean isAccountSetupCompleted(AccountSetupEntity entity) {
        return switch (entity.getUserType()) {
            case STAFF ->
                    Boolean.TRUE.equals(staffRepo.findById(Long.valueOf(entity.getUserId())).orElseThrow().getAccountSetupCompleted());
            case PATIENT ->
                    Boolean.TRUE.equals(patientRepo.findById(entity.getUserId()).orElseThrow().getAccountSetupCompleted());
            default -> throw new IllegalArgumentException("Unsupported user type: " + entity.getUserType());
        };
    }

    /**
     * Looks up the role type for a staff user. Returns null for non-staff users.
     *
     * @throws IllegalStateException if the staff user has no role assigned
     */
    public RoleType getRoleType(UserType userType, String userId) {
        if (!UserType.STAFF.equals(userType)) return null;
        return getRoleType(staffRepo.findById(Long.valueOf(userId)).orElseThrow());
    }

    /**
     * Looks up the role type from an already-loaded StaffEntity (avoids a redundant DB call).
     *
     * @throws IllegalStateException if the staff entity has no role assigned
     */
    public RoleType getRoleType(@NotNull StaffEntity staffEntity) {
        Long roleId = staffEntity.getRoleId();
        if (roleId == null) throw new IllegalStateException("Staff user must have a role assigned");
        return roleRepo.findById(roleId).map(RoleEntity::getType).orElseThrow();
    }
    //#endregion
}
