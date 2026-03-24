package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

@Service
@Validated
public class AccountSetupStateService {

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
    //#endregion

}