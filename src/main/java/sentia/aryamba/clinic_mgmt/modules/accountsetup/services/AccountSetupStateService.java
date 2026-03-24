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
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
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
    private final OtpSessionFetchHelper otpSessionFetchHelper;

    /**
     * Public helper for loading an active and non-expired account setup entity.
     * Throws domain exceptions when not found or when setup session is inactive/expired.
     */
    public AccountSetupEntity requireActiveAccountSetupEntity(@NotBlank String accountSetupId) {
        AccountSetupEntity accountSetupEntity = accountSetupRepo.findById(accountSetupId)
                .orElseThrow(AccountSetupEntityNotFoundException::new);
        if (!Boolean.TRUE.equals(accountSetupEntity.getIsActive()) || accountSetupEntity.isExpired()) {
            throw new AccountSetupEntityExpiredException();
        }
        return accountSetupEntity;
    }

    /**
     * Resolves current account setup state for an account setup id.
     * Includes verification-step payload only for primary/secondary verification steps.
     */
    public AccountSetupState getCurrentState(@NotBlank String accountSetupId) {
        AccountSetupEntity accountSetupEntity = requireActiveAccountSetupEntity(accountSetupId);
        Long facilityId = accountSetupEntity.getFacilityId();
        if (isAccountSetupCompleted(accountSetupEntity)) {
            throw new AccountSetupAlreadyCompletedException();
        }

        AccountSetupStep currentStep = computeCurrentStep(accountSetupEntity, facilityId);
        VerificationStepState verificationStepState = null;
        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(currentStep)
                || AccountSetupStep.SECONDARY_VERIFICATION.equals(currentStep)) {
            verificationStepState = getCurrentVerificationStepData(currentStep, accountSetupEntity, facilityId);
        }
        return new AccountSetupState(accountSetupEntity.getAccountSetupId(), currentStep, verificationStepState);
    }

    //#region Get Current Account Setup Step

    /**
     * Determines the current step in the account setup process.
     *
     * <p>Step order: PRIMARY_VERIFICATION → SECONDARY_VERIFICATION → PASSWORD_SETUP
     * → DOCTOR_PROFILE_SETUP (STAFF + DOCTOR only) → COMPLETED
     *
     * @param mustVerifyEmail if true, email must be verified (not just skipped) to proceed
     * @param mustVerifyPhone if true, phone must be verified (not just skipped) to proceed
     * @throws IllegalArgumentException if userType/roleType combination is invalid
     */
    public AccountSetupStep getCurrentAccountStep(
            @NotNull UserType userType,
            RoleType roleType,
            @NotNull VerificationMode primaryVerificationMode,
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
        boolean isEmailProcessed = mustVerifyEmail ? isEmailVerified : (isEmailVerified || emailVerificationSkippedAt != null);

        boolean isPhoneVerified = phoneVerifiedAt != null;
        boolean isPhoneProcessed = mustVerifyPhone ? isPhoneVerified : (isPhoneVerified || phoneVerificationSkippedAt != null);

        if (VerificationMode.EMAIL.equals(primaryVerificationMode)) {
            if (!isEmailVerified) return AccountSetupStep.PRIMARY_VERIFICATION;
            if (!isPhoneProcessed) return AccountSetupStep.SECONDARY_VERIFICATION;
        } else if (VerificationMode.PHONE.equals(primaryVerificationMode)) {
            if (!isPhoneVerified) return AccountSetupStep.PRIMARY_VERIFICATION;
            if (!isEmailProcessed) return AccountSetupStep.SECONDARY_VERIFICATION;
        } else {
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
     * Lightweight method to get only the current account setup step.
     * Does not include verification step state or OTP session data.
     * Use this when you only need to know what step the user is on.
     *
     * @param accountSetupId The account setup ID
     * @return The current AccountSetupStep
     * @throws AccountSetupEntityNotFoundException if account setup not found
     * @throws AccountSetupEntityExpiredException    if setup session is inactive/expired
     */
    public AccountSetupStep getCurrentAccountStep(@NotBlank String accountSetupId) {
        AccountSetupEntity accountSetupEntity = requireActiveAccountSetupEntity(accountSetupId);
        Long facilityId = accountSetupEntity.getFacilityId();
        return computeCurrentStep(accountSetupEntity, facilityId);
    }
    //#endregion

    //#region Current-state Helpers

    private AccountSetupStep computeCurrentStep(@NotNull AccountSetupEntity accountSetupEntity, @NotNull Long facilityId) {
        boolean mustVerifyEmail = getMustVerifyEmail(
                accountSetupEntity.getUserType(),
                facilityId
        );
        boolean mustVerifyPhone = getMustVerifyPhone(
                accountSetupEntity.getUserType(),
                facilityId
        );
        return getCurrentAccountStep(
                accountSetupEntity.getUserType(),
                getRoleType(accountSetupEntity.getUserType(), accountSetupEntity.getUserId()),
                accountSetupEntity.getPrimaryVerificationMode(),
                accountSetupEntity.getEmailVerifiedAt(),
                accountSetupEntity.getEmailVerificationSkippedAt(),
                accountSetupEntity.getPhoneVerifiedAt(),
                accountSetupEntity.getPhoneVerificationSkippedAt(),
                accountSetupEntity.getPasswordSetupCompletedAt(),
                accountSetupEntity.getDoctorProfileSetupCompletedAt(),
                mustVerifyEmail,
                mustVerifyPhone
        );
    }

    private VerificationStepState getCurrentVerificationStepData(
            @NotNull AccountSetupStep currentStep,
            @NotNull AccountSetupEntity accountSetupEntity,
            @NotNull Long facilityId
    ) {
        if (!AccountSetupStep.PRIMARY_VERIFICATION.equals(currentStep)
                && !AccountSetupStep.SECONDARY_VERIFICATION.equals(currentStep)) {
            throw new IllegalArgumentException("Unsupported verification step: " + currentStep);
        }

        VerificationMode verificationMode = resolveVerificationMode(currentStep, accountSetupEntity.getPrimaryVerificationMode());
        String identifier = resolveIdentifierByMode(accountSetupEntity, verificationMode);
        String currentOtpSessionId = resolveSessionIdByMode(accountSetupEntity, verificationMode);

        VerificationStepState state = new VerificationStepState();
        state.setVerificationMode(verificationMode);
        state.setMaskedIdentifier(maskIdentifierByMode(identifier, verificationMode));
        state.setMustVerify(resolveMustVerify(currentStep, accountSetupEntity.getUserType(), verificationMode, facilityId));

        OtpSessionAndCurrentOtp otpSessionAndCurrentOtp = fetchOtpSessionAndCurrentOtp(currentOtpSessionId);
        state.setOtpSessionData(buildOtpSessionData(otpSessionAndCurrentOtp, facilityId));
        return state;
    }

    private OtpSessionAndCurrentOtp fetchOtpSessionAndCurrentOtp(String currentOtpSessionId) {
        if (StringUtils.isBlank(currentOtpSessionId)) {
            return null;
        }
        return otpSessionFetchHelper.fetchNotExpiredOtpSessionAndCurrentOtp(currentOtpSessionId);
    }

    private OtpSessionData buildOtpSessionData(OtpSessionAndCurrentOtp otpSessionAndCurrentOtp, Long facilityId) {
        if (otpSessionAndCurrentOtp == null) {
            return null;
        }
        LocalDateTime createdAt = otpSessionAndCurrentOtp.otpCode().getCreatedAt();
        LocalDateTime expiresAt = otpSessionAndCurrentOtp.otpCode().getExpiresAt();
        int expiryMinutes = 0;
        if (createdAt != null && expiresAt != null) {
            expiryMinutes = (int) Math.max(0, Duration.between(createdAt, expiresAt).toMinutes());
        }
        return new OtpSessionData(
                otpSessionAndCurrentOtp.otpSession().getOtpSessionId(),
                LocalDateTime.now().plusSeconds(accountSetupConfigHelper.getOtpResendCooldownSeconds(facilityId)),
                expiryMinutes
        );
    }

    private String resolveIdentifierByMode(AccountSetupEntity accountSetupEntity, VerificationMode verificationMode) {
        if (VerificationMode.EMAIL.equals(verificationMode)) {
            return accountSetupEntity.getEmail();
        }
        return accountSetupEntity.getPhone();
    }

    private String resolveSessionIdByMode(AccountSetupEntity accountSetupEntity, VerificationMode verificationMode) {
        if (VerificationMode.EMAIL.equals(verificationMode)) {
            return accountSetupEntity.getCurrentEmailVerificationSessionId();
        }
        return accountSetupEntity.getCurrentPhoneVerificationSessionId();
    }

    private VerificationMode resolveVerificationMode(AccountSetupStep currentStep, VerificationMode primaryVerificationMode) {
        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(currentStep)) {
            return primaryVerificationMode;
        }
        return resolveSecondaryMode(primaryVerificationMode);
    }

    private VerificationMode resolveSecondaryMode(VerificationMode primaryVerificationMode) {
        if (VerificationMode.EMAIL.equals(primaryVerificationMode)) {
            return VerificationMode.PHONE;
        }
        if (VerificationMode.PHONE.equals(primaryVerificationMode)) {
            return VerificationMode.EMAIL;
        }
        throw new IllegalArgumentException("Invalid primary verification mode: " + primaryVerificationMode);
    }

    private String maskIdentifierByMode(String identifier, VerificationMode verificationMode) {
        if (StringUtils.isBlank(identifier)) {
            return null;
        }
        if (VerificationMode.EMAIL.equals(verificationMode)) {
            return IdentifierUtil.maskEmail(identifier);
        }
        return IdentifierUtil.maskPhone(identifier);
    }

    private boolean resolveMustVerify(
            AccountSetupStep currentStep,
            UserType userType,
            VerificationMode verificationMode,
            Long facilityId
    ) {
        if (AccountSetupStep.PRIMARY_VERIFICATION.equals(currentStep)) {
            return true;
        }
        if (UserType.STAFF.equals(userType)) {
            if (VerificationMode.EMAIL.equals(verificationMode)) {
                return accountSetupConfigHelper.getStaffMustVerifyEmail(facilityId);
            }
            return accountSetupConfigHelper.getStaffMustVerifyPhone(facilityId);
        }
        if (UserType.PATIENT.equals(userType)) {
            if (VerificationMode.EMAIL.equals(verificationMode)) {
                return accountSetupConfigHelper.getPatientMustVerifyEmail(facilityId);
            }
            return accountSetupConfigHelper.getPatientMustVerifyPhone(facilityId);
        }
        throw new IllegalArgumentException("Unsupported user type: " + userType);
    }


    /**
     * Checks if account setup is already completed by verifying the corresponding flag in StaffEntity or PatientEntity.
     */
    private boolean isAccountSetupCompleted(AccountSetupEntity accountSetupEntity) {
        if (UserType.STAFF.equals(accountSetupEntity.getUserType())) {
            StaffEntity staffEntity = staffRepo.findById(Long.valueOf(accountSetupEntity.getUserId())).orElseThrow();
            return Boolean.TRUE.equals(staffEntity.getAccountSetupCompleted());
        }
        if (UserType.PATIENT.equals(accountSetupEntity.getUserType())) {
            PatientEntity patientEntity = patientRepo.findById(accountSetupEntity.getUserId()).orElseThrow();
            return Boolean.TRUE.equals(patientEntity.getAccountSetupCompleted());
        }
        throw new IllegalArgumentException("Unsupported user type: " + accountSetupEntity.getUserType());
    }

    /**
     * Get the role type for the account setup entity if it's a staff user.
     * Returns null for patient users or if staff has no role assigned.
     */
    public RoleType getRoleType(UserType userType, String userId) {
        if (!UserType.STAFF.equals(userType)) {
            return null;
        }
        StaffEntity staffEntity = staffRepo.findById(Long.valueOf(userId)).orElseThrow();
        Long roleId = staffEntity.getRoleId();
        if (roleId == null) {
            throw new IllegalStateException("Staff user must have a role assigned");
        }
        return roleRepo.findById(roleId).map(RoleEntity::getType).orElseThrow();
    }

    /**
     * Get the role type from an already-loaded StaffEntity.
     * Use this to avoid redundant database queries when you already have the entity.
     *
     * @param staffEntity The staff entity (must not be null)
     * @return The RoleType
     * @throws IllegalStateException if staff has no role assigned
     */
    public RoleType getRoleType(@NotNull StaffEntity staffEntity) {
        Long roleId = staffEntity.getRoleId();
        if (roleId == null) {
            throw new IllegalStateException("Staff user must have a role assigned");
        }
        return roleRepo.findById(roleId).map(RoleEntity::getType).orElseThrow();
    }

    private boolean getMustVerifyEmail(UserType userType, Long facilityId) {
        if (UserType.STAFF.equals(userType)) {
            return accountSetupConfigHelper.getStaffMustVerifyEmail(facilityId);
        }
        if (UserType.PATIENT.equals(userType)) {
            return accountSetupConfigHelper.getPatientMustVerifyEmail(facilityId);
        }
        throw new IllegalArgumentException("Unsupported user type: " + userType);
    }

    private boolean getMustVerifyPhone(UserType userType, Long facilityId) {
        if (UserType.STAFF.equals(userType)) {
            return accountSetupConfigHelper.getStaffMustVerifyPhone(facilityId);
        }
        if (UserType.PATIENT.equals(userType)) {
            return accountSetupConfigHelper.getPatientMustVerifyPhone(facilityId);
        }
        throw new IllegalArgumentException("Unsupported user type: " + userType);
    }
    //#endregion
}