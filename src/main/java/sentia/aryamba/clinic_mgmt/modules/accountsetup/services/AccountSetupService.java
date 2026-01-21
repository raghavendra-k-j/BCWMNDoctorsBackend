package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupPolicy;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStatus;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupService {

    private final AppMessageSource ms;
    private final AccountSetupHelper accountSetupHelper;
    private final IDAConfigHelper idaConfigHelper;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;

    //#region Get Account Setup Policy

    /**
     * Retrieves the account setup policy for the actor
     */
    public AccountSetupPolicy getAccountSetupPolicy(@NotNull CurrentActor actor) {
        return accountSetupHelper.getAccountSetupPolicy(actor.getFacilityId(), actor.getType());
    }
    //#endregion


    //#region Get Account Setup Status

    /// Retires the account setup status for the actor
    public AccountSetupStatus getAccountSetupStatus(@NotNull CurrentActor actor) {
        if (actor.getType().isStaff()) {
            return accountSetupHelper.getAccountSetupStatusForStaff(actor.getId());
        } else if (actor.getType().isPatient()) {
            return accountSetupHelper.getAccountSetupStatusForPatient(actor.getId().toString());
        } else {
            throw new UnsupportedOperationException("Unsupported user type: " + actor.getType());
        }
    }
    //#endregion


    //#region Refresh Account Setup Status
    @Transactional
    public AccountSetupStatus refreshAccountSetupStatus(@NotNull CurrentActor actor) {
        if (actor.getType().isStaff()) {
            accountSetupHelper.recomputeAccountSetupStatusForStaff(actor.getId());
        } else if (actor.getType().isPatient()) {
            accountSetupHelper.recomputeAccountSetupStatusForPatient(actor.getId().toString());
        } else {
            throw new UnsupportedOperationException("Unsupported user type: " + actor.getType());
        }
        return getAccountSetupStatus(actor);
    }
    //#endregion


    //#region Skip Email Verification

    /**
     * Skips email verification for the current actor.
     * Only allowed if email verification is not required by policy.
     */
    @Transactional
    public void skipEmailVerification(@NotNull CurrentActor actor) {
        if (actor.getType().isStaff()) {
            skipEmailVerificationForStaff(actor);
        } else if (actor.getType().isPatient()) {
            skipEmailVerificationForPatient(actor);
        } else {
            throw new UnsupportedOperationException("Unsupported user type: " + actor.getType());
        }
    }

    private void skipEmailVerificationForStaff(@NotNull CurrentActor actor) {
        // Check whether skipping is allowed by policy
        if (idaConfigHelper.isStaffEmailVerificationRequired(actor.getFacilityId())) {
            throw failSkipEmailVerification(HttpError.badRequest(ms.get(MIdentityAccess.skip_email_verification_not_allowed_detail)));
        }

        // Fetch Staff Entity
        var staffEither = staffHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
        if (staffEither.isError()) {
            throw failSkipEmailVerification(staffEither.getError());
        }
        var staff = staffEither.getValue();

        // Check if already verified - nothing to skip
        if (Boolean.TRUE.equals(staff.getIsEmailVerified())) {
            return; // Already verified, no need to skip
        }

        // Check if already skipped - no update needed
        if (staff.getEmailVerificationSkippedAt() != null) {
            return; // Already skipped, avoid unnecessary update
        }

        // Mark Email Verification as Skipped
        staff.setEmailVerificationSkippedAt(LocalDateTime.now());
        staffRepo.save(staff);
    }

    private void skipEmailVerificationForPatient(@NotNull CurrentActor actor) {
        // Check whether skipping is allowed by policy
        if (idaConfigHelper.isPatientEmailVerificationRequired(actor.getFacilityId())) {
            throw failSkipEmailVerification(HttpError.badRequest(ms.get(MIdentityAccess.skip_email_verification_not_allowed_detail)));
        }

        // Fetch Patient Entity
        var patientEither = patientHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId().toString());
        if (patientEither.isError()) {
            throw failSkipEmailVerification(patientEither.getError());
        }
        var patient = patientEither.getValue();

        // Check if already verified - nothing to skip
        if (Boolean.TRUE.equals(patient.getIsEmailVerified())) {
            return; // Already verified, no need to skip
        }

        // Check if already skipped - no update needed
        if (patient.getEmailVerificationSkippedAt() != null) {
            return; // Already skipped, avoid unnecessary update
        }

        // Mark Email Verification as Skipped
        patient.setEmailVerificationSkippedAt(LocalDateTime.now());
        patientRepo.save(patient);
    }

    private HttpException failSkipEmailVerification(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.skip_email_verification_failed_title), error);
    }
    //#endregion


    //#region Skip Phone Verification

    /**
     * Skips phone verification for the current actor.
     * Only allowed if phone verification is not required by policy.
     */
    @Transactional
    public void skipPhoneVerification(@NotNull CurrentActor actor) {
        if (actor.getType().isStaff()) {
            skipPhoneVerificationForStaff(actor);
        } else if (actor.getType().isPatient()) {
            skipPhoneVerificationForPatient(actor);
        } else {
            throw new UnsupportedOperationException("Unsupported user type: " + actor.getType());
        }
    }

    private void skipPhoneVerificationForStaff(@NotNull CurrentActor actor) {
        // Check whether skipping is allowed by policy
        if (idaConfigHelper.isStaffPhoneVerificationRequired(actor.getFacilityId())) {
            throw failSkipPhoneVerification(HttpError.badRequest(ms.get(MIdentityAccess.skip_phone_verification_not_allowed_detail)));
        }

        // Fetch Staff Entity
        var staffEither = staffHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
        if (staffEither.isError()) {
            throw failSkipPhoneVerification(staffEither.getError());
        }
        var staff = staffEither.getValue();

        // Check if already verified - nothing to skip
        if (Boolean.TRUE.equals(staff.getIsPhoneVerified())) {
            return; // Already verified, no need to skip
        }

        // Check if already skipped - no update needed
        if (staff.getPhoneVerificationSkippedAt() != null) {
            return; // Already skipped, avoid unnecessary update
        }

        // Mark Phone Verification as Skipped
        staff.setPhoneVerificationSkippedAt(LocalDateTime.now());
        staffRepo.save(staff);
    }

    private void skipPhoneVerificationForPatient(@NotNull CurrentActor actor) {
        // Check whether skipping is allowed by policy
        if (idaConfigHelper.isPatientPhoneVerificationRequired(actor.getFacilityId())) {
            throw failSkipPhoneVerification(HttpError.badRequest(ms.get(MIdentityAccess.skip_phone_verification_not_allowed_detail)));
        }

        // Fetch Patient Entity
        var patientEither = patientHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId().toString());
        if (patientEither.isError()) {
            throw failSkipPhoneVerification(patientEither.getError());
        }
        var patient = patientEither.getValue();

        // Check if already verified - nothing to skip
        if (Boolean.TRUE.equals(patient.getIsPhoneVerified())) {
            return; // Already verified, no need to skip
        }

        // Check if already skipped - no update needed
        if (patient.getPhoneVerificationSkippedAt() != null) {
            return; // Already skipped, avoid unnecessary update
        }

        // Mark Phone Verification as Skipped
        patient.setPhoneVerificationSkippedAt(LocalDateTime.now());
        patientRepo.save(patient);
    }

    private HttpException failSkipPhoneVerification(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.skip_phone_verification_failed_title), error);
    }
    //#endregion


    //#region Skip Doctor Profile Setup

    /**
     * Skips doctor profile setup for the current staff.
     * Only allowed if doctor profile setup is not required by policy.
     */
    @Transactional
    public void skipDoctorProfileSetup(@NotNull CurrentStaff actor) {
        // Check Weather Skipping is allowed
        boolean isRequired = idaConfigHelper.isDoctorProfileSetupRequired(actor.getFacilityId());
        if (isRequired) {
            throw failSkipDoctorProfile(HttpError.badRequest(ms.get(MIdentityAccess.skip_doctor_profile_setup_not_allowed_detail)));
        }

        // Fetch Staff Entity
        var staffEntityEither = staffHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
        if (staffEntityEither.isError()) {
            throw failSkipDoctorProfile(staffEntityEither.getError());
        }
        var staffEntity = staffEntityEither.getValue();

        // Mark Doctor Profile Setup as Skipped
        DoctorEntity doctorEntity = staffHelperService.requireDoctorEntityDoctor(staffEntity);
        if (doctorEntity.getDoctorProfileSetupSkippedAt() == null) {
            doctorEntity.setDoctorProfileSetupSkippedAt(LocalDateTime.now());
            doctorRepo.save(doctorEntity);
        }
    }

    private HttpException failSkipDoctorProfile(HttpError error) {
        return HttpException.fromError(ms.get(MIdentityAccess.skip_doctor_profile_setup_failed_title), error);
    }
    //#endregion
}