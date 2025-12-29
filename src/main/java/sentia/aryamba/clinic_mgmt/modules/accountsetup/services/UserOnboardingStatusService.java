package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.PatientOnboardingStatus;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.StaffOnboardingStatus;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.UserOnboardingStatus;
import sentia.aryamba.clinic_mgmt.modules.identityverification.models.ContactVerificationStatus;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.util.function.Supplier;


/**
 * Responsible for
 * - Retrieving the user onboarding status for both staff and patient
 * */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class UserOnboardingStatusService {

    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final IdentityAccessConfigHelper identityAccessConfigHelper;
    private final RoleRepo roleRepo;
    private final DoctorRepo doctorRepo;
    private final AppMessageSource ms;

    //#region Public Entry Points

    @Transactional(readOnly = true)
    public UserOnboardingStatus getUserOnboardingStatus(@NotNull CurrentActor actor) {
        UserType userType = actor.getType();
        Long facilityId = actor.getFacilityId();
        Long actorId = actor.getId();

        if (userType.isStaff()) {
            return handleOnboardingStatus(() -> getStaffOnboardingStatus(facilityId, actorId));
        }
        if (userType.isPatient()) {
            return handleOnboardingStatus(() -> getPatientOnboardingStatus(facilityId, actorId));
        }

        throw new UnsupportedOperationException("Onboarding status not supported for type: " + userType.getValue());
    }

    //#endregion

    //#region Staff Onboarding Logic

    private ResEither<HttpError, UserOnboardingStatus> getStaffOnboardingStatus(Long facilityId, Long staffId) {
        var staffEither = staffHelperService.findActiveSelfEither(facilityId, staffId);
        if (staffEither.isError()) return ResEither.error(staffEither.getError());

        StaffEntity staffEntity = staffEither.getValue();
        StaffOnboardingStatus status = new StaffOnboardingStatus();
        status.setUserType(UserType.STAFF);

        // Map Verification Status
        ContactVerificationStatus vStatus = new ContactVerificationStatus();
        vStatus.setEmailVerificationEnabled(identityAccessConfigHelper.getStaffEmailVerificationEnabled(facilityId));
        vStatus.setEmailVerificationRequired(identityAccessConfigHelper.getStaffEmailVerificationRequired(facilityId));
        vStatus.setEmailVerified(Boolean.TRUE.equals(staffEntity.getIsEmailVerified()));
        vStatus.setPhoneVerificationEnabled(identityAccessConfigHelper.getStaffPhoneVerificationEnabled(facilityId));
        vStatus.setPhoneVerificationRequired(identityAccessConfigHelper.getStaffPhoneVerificationRequired(facilityId));
        vStatus.setPhoneVerified(Boolean.TRUE.equals(staffEntity.getIsPhoneVerified()));
        status.setContactVerificationStatus(vStatus);

        // Check Doctor Profile requirements
        RoleEntity roleType = roleRepo.findById(staffEntity.getRoleId()).orElseThrow(() -> new DataInConsistentException("Role not found for roleId: " + staffEntity.getRoleId()));
        if (roleType.getType().isDoctor()) {
            DoctorEntity doctorEntity = doctorRepo.findById(staffEntity.getStaffId())
                    .orElseThrow(() -> new DataInConsistentException("DoctorEntity not found for the staffEntity id: " + staffEntity.getStaffId()));

            status.setDoctorProfileSetupEnabled(identityAccessConfigHelper.getStaffDoctorProfileSetupEnabled(facilityId));
            status.setDoctorProfileSetupRequired(identityAccessConfigHelper.getStaffDoctorProfileSetupRequired(facilityId));
            status.setDoctorProfileSetupComplete(doctorEntity.getDoctorProfileCompleted());
        }

        // Onboarding Completed
        status.setOnboardingCompleted(Boolean.TRUE.equals(staffEntity.getOnboardingCompleted()));

        return ResEither.value(status);
    }

    //#endregion

    //#region Patient Onboarding Logic

    private ResEither<HttpError, UserOnboardingStatus> getPatientOnboardingStatus(Long facilityId, Long patientId) {
        var patientEither = patientHelperService.findActiveEither(facilityId, patientId);
        if (patientEither.isError()) return ResEither.error(patientEither.getError());

        PatientEntity patient = patientEither.getValue();

        // Build Status
        PatientOnboardingStatus status = new PatientOnboardingStatus();
        status.setUserType(UserType.PATIENT);

        // Contact Verification Status
        ContactVerificationStatus vStatus = new ContactVerificationStatus();
        vStatus.setEmailVerificationEnabled(identityAccessConfigHelper.getPatientEmailVerificationEnabled(facilityId));
        vStatus.setEmailVerificationRequired(identityAccessConfigHelper.getPatientEmailVerificationRequired(facilityId));
        vStatus.setEmailVerified(Boolean.TRUE.equals(patient.getIsEmailVerified()));
        vStatus.setPhoneVerificationEnabled(identityAccessConfigHelper.getPatientPhoneVerificationEnabled(facilityId));
        vStatus.setPhoneVerificationRequired(identityAccessConfigHelper.getPatientPhoneVerificationRequired(facilityId));
        vStatus.setPhoneVerified(Boolean.TRUE.equals(patient.getIsPhoneVerified()));
        status.setContactVerificationStatus(vStatus);

        // Onboarding Completed
        status.setOnboardingCompleted(Boolean.TRUE.equals(patient.getOnboardingCompleted()));

        return ResEither.value(status);
    }

    //#endregion

    //#region Internal Helpers
    private UserOnboardingStatus handleOnboardingStatus(Supplier<ResEither<HttpError, UserOnboardingStatus>> statusSupplier) {
        var resEither = statusSupplier.get();
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MIdentityAccess.get_onboarding_status_failed_title), resEither.getError());
        }
        return resEither.getValue();
    }
    //#endregion

}