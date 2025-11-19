package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistory;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.MedicalHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class MedicalHistoryUpsertService {

    private final MedicalHistoryRepo medicalHistoryRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final MedicalHistoryHelper medicalHistoryHelper;

    public MedicalHistoryDetails updateMedicalHistory(CurrentStaff actor, MedicalHistoryReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getPatientId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Do Update
        ResEither<HttpError, MedicalHistoryEntity> updateEither = doUpdateMedicalHistory(actor, req);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MMedicalHistory.update_patientmedicalhistory_failed_title), updateEither.getError());
        }

        // Build and Return patient Detail
        MedicalHistoryEntity updatedMedicalHistory = updateEither.getValue();
        return medicalHistoryHelper.buildMedicalHistoryDetail(updatedMedicalHistory);
    }


    private ResEither<HttpError, MedicalHistoryEntity> doUpdateMedicalHistory(CurrentStaff actor, MedicalHistoryReq req) {
        // Fetch Existing patient
        MedicalHistoryEntity entity = medicalHistoryRepo
                .findByBranchIdAndPatientId(actor.getBranchId(), req.getPatientId())
                .orElse(null);

        if (entity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MMedicalHistory.patientmedicalhistory_not_found_title, MMedicalHistory.patientmedicalhistory_not_found_details)));
        }

        // Clone for Audit
        MedicalHistoryEntity oldEntity = entity.clone();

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

        // Update patient Entity

//        role.setFacilityId(req.getFacility_id());
//        role.setBranchId(req.getBranch_id());
//        role.setHospitalNo(req.getHospital_no());
        entity.setPastHistory(req.getPastHistory());
        entity.setPastHistoryHasRisk(req.getPastHistoryHasRisk());
        entity.setPersonalHistory(req.getPersonalHistory());
        entity.setPersonalHistoryHasRisk(req.getPersonalHistoryHasRisk());
        entity.setFamilyHistory(req.getFamilyHistory());
        entity.setFamilyHistoryHasRisk(req.getFamilyHistoryHasRisk());
        entity.setPresentMedication(req.getPresentMedication());
        entity.setAllergies(req.getAllergies());
        entity.setSurgicalHistory(req.getSurgicalHistory());


       /* role.setIsActive(req.getIs_active());
        role.setInactivatedAt(req.getInactivated_at());
        role.setInactivatedReason(req.getInactivated_reason());
        role.setCreatedBy(req.getCreated_by());
        role.setCreatedAt(req.getCreated_at());
        role.setUpdatedBy(req.getUpdated_by());
        role.setUpdatedAt(req.getUpdated_at());*/

//        entity.setUpdater(actor.getId(), actor.getUsername());


        // Save
        MedicalHistoryEntity medicalHistoryEntity = medicalHistoryRepo.save(entity);

        // Audit Changes
        auditHelperService.auditUpdates(medicalHistoryEntity, oldEntity, actor);
        return ResEither.value(medicalHistoryEntity);
    }


}
