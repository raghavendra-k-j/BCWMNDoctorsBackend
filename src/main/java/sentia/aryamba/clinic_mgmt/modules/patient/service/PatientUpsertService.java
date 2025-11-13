package sentia.aryamba.clinic_mgmt.modules.patient.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patient.models.PatientRegDetails;
import sentia.aryamba.clinic_mgmt.modules.patient.models.UpsertPatientRegReq;
import sentia.aryamba.clinic_mgmt.modules.patient.repository.PatientRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class PatientUpsertService {

    private final PatientRepository roleRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final PatientHelperService roleHelperService;

    public PatientRegDetails updatePatient(CurrentStaff actor, UpsertPatientRegReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getWoman_id() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Do Update
        ResEither<HttpError, Patient> updateEither = doUpdatePatient(actor, req);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MRoleMgmt.update_role_failed_title), updateEither.getError());
        }

        // Build and Return Role Detail
        Patient updatedPatient = updateEither.getValue();
        return roleHelperService.buildPateientDetail(updatedPatient);
    }

    private ResEither<HttpError, Patient> doUpdatePatient(CurrentStaff actor, UpsertPatientRegReq req) {
        // Fetch Existing Role
        Patient role = roleRepo
                .findByFacilityIdAndBranchIdAndWomanId(actor.getFacilityId(), actor.getBranchId(), req.getWoman_id());
               // .orElse(null);

        if (role == null) {
            return ResEither.error(HttpError.notFound(ms.get(MRoleMgmt.role_not_found_title, MRoleMgmt.role_not_found_details)));
        }

        // Clone for Audit
        Patient oldEntity = role.clone();

       /* // Validate Name
        String nameError = normalizeAndValidateName(req, req.getName());
        if (nameError != null) {
            return ResEither.error(HttpError.badRequest(nameError));
        }

        // Validate Description
        String descriptionError = normalizeAndValidateDescription(req, req.getDescription());
        if (descriptionError != null) {
            return ResEither.error(HttpError.badRequest(descriptionError));
        }

        // Uniqueness Check excluding current id
        boolean nameExists = roleRepo.existsByFacilityIdAndBranchIdAndNameAndIdNot(
                actor.getFacilityId(), actor.getBranchId(), req.getName(), req.getId()
        );
        if (nameExists) {
            return ResEither.error(HttpError.conflict(ms.get(MRoleMgmt.upsert_role_name_already_exists_detail)));
        }
*/
        // Update Role Entity
        role.setAddressLine1(req.getAddress_line1());
        role.setAddressLine2(req.getAddress_line2());
//        role.setUpdater(actor.getId(), actor.getUsername());

        // Save
        Patient roleEntity = roleRepo.save(role);

        // Update Permissions
//        updateRolePermissions(roleEntity.getId(), req.getPermissionIds());

        // Audit Changes
        auditHelperService.auditUpdates(roleEntity, oldEntity, actor);
        return ResEither.value(roleEntity);
    }

}
