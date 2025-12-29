package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MAccountSetup;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStatus;
import sentia.aryamba.clinic_mgmt.modules.legaldocs.services.ConsentAcceptanceHelperService;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.PasswordChangeRequirementService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupService {

    private final AppMessageSource ms;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final PasswordChangeRequirementService passwordChangeRequirementService;
    private final ConsentAcceptanceHelperService consentAcceptanceHelperService;
    private final RoleRepo roleRepo;
    private final DoctorRepo doctorRepo;

    //#region Get Account Setup Status
    public AccountSetupStatus getAccountSetupStatus(@NotNull CurrentActor actor) {
        UserType userType = actor.getType();

        // Build response
        AccountSetupStatus accountSetupStatus = new AccountSetupStatus();
        if (userType.isStaff()) {
            accountSetupStatus.setConsentAcceptance(consentAcceptanceHelperService.getConsentAcceptanceForStaff(actor.getId()));
            accountSetupStatus.setPasswordChangeRequirement(passwordChangeRequirementService.getPasswordChangeRequirementForStaff(actor.getId()));
            CurrentStaff currentStaff = (CurrentStaff) actor;
            Long roleId = currentStaff.getRoleId();
            RoleEntity roleEntity = roleRepo.findById(roleId).orElseThrow(() -> new DataInConsistentException("Role not found for id: " + roleId + " for staff id: " + currentStaff.getId()));
            if (RoleType.DOCTOR.equals(roleEntity.getType())) {
                Boolean doctorProfileCompleted = doctorRepo.findByStaffId(currentStaff.getId()).map(doctor -> Boolean.TRUE.equals(doctor.getDoctorProfileCompleted())).orElseThrow(() -> new DataInConsistentException("Doctor entity not found for staff id: " + currentStaff.getId()));
                accountSetupStatus.setDoctorProfileCompleted(doctorProfileCompleted);
            }
        } else {
            accountSetupStatus.setConsentAcceptance(consentAcceptanceHelperService.getConsentAcceptanceForPatient(actor.getId()));
            accountSetupStatus.setPasswordChangeRequirement(passwordChangeRequirementService.getPasswordChangeRequirementForPatient(actor.getId()));
        }
        return accountSetupStatus;
    }

    private void failGetAccountSetupStatus(HttpError error) {
        throw HttpException.fromError(ms.get(MAccountSetup.get_account_setup_status_failed_title), error);
    }
    //#endregion

    //#region Accept Consent
    @Transactional
    public void acceptConsent(@NotNull CurrentActor actor) {
        UserType userType = actor.getType();
        Integer currentVersion = consentAcceptanceHelperService.getCurrentDocumentVersionForUserType(actor.getFacilityId(), userType);
        if (currentVersion == null) {
            failAcceptConsent(HttpError.notFound(ms.get(MAccountSetup.accept_consent_document_not_found_detail)));
        }
        if (userType.isStaff()) {
            var staffEither = staffHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
            if (staffEither.isError()) {
                HttpError error = staffEither.getError();
                throw HttpException.fromError(error);
            }
            StaffEntity staffEntity = staffEither.getValue();

            // Check if already accepted for current version
            if (staffEntity.getConsentAcceptedAt() != null && staffEntity.getConsentAcceptedVersion() != null && staffEntity.getConsentAcceptedVersion().equals(currentVersion)) {
                return; // Already accepted, ignore silently
            }

            staffEntity.setConsentAcceptedAt(LocalDateTime.now());
            staffEntity.setConsentAcceptedVersion(currentVersion);
        } else {
            var patientEither = patientHelperService.findActiveSelfEither(actor.getFacilityId(), actor.getId());
            if (patientEither.isError()) {
                HttpError error = patientEither.getError();
                throw HttpException.fromError(error);
            }
            PatientEntity patientEntity = patientEither.getValue();

            // Check if already accepted for current version
            if (patientEntity.getConsentAcceptedAt() != null && patientEntity.getConsentAcceptedVersion() != null && patientEntity.getConsentAcceptedVersion().equals(currentVersion)) {
                return; // Already accepted, ignore silently
            }

            patientEntity.setConsentAcceptedAt(LocalDateTime.now());
            patientEntity.setConsentAcceptedVersion(currentVersion);
        }
    }

    private void failAcceptConsent(HttpError error) {
        throw HttpException.fromError(ms.get(MAccountSetup.accept_consent_failed_title), error);
    }
    //#endregion

}