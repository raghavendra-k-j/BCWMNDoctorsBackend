package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MObstetricSummary;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObsSummaryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSumaryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricSummaryRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class ObstetricSummaryUpsertService {

    private final ObstetricSummaryRepo obstetricSummaryRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final ObstetricSummaryHelper obstetricSummaryHelper;

    public ObstetricSummaryDetails updateObstetricSummary(CurrentStaff actor, ObstetricSumaryReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getPatientId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Do Update
        ResEither<HttpError, ObsSummaryEntity> updateEither = doUpdateObstetricSummary(actor, req);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MObstetricSummary.update_patientobstetricsummary_failed_title), updateEither.getError());
        }

        // Build and Return patient Detail
        ObsSummaryEntity updatedObstetricSummary = updateEither.getValue();
        return obstetricSummaryHelper.buildObstetricSummary(updatedObstetricSummary);
    }

    private ResEither<HttpError, ObsSummaryEntity> doUpdateObstetricSummary(CurrentStaff actor, ObstetricSumaryReq req) {
        // Fetch Existing patient
        ObsSummaryEntity entity = obstetricSummaryRepo
                .findByPatientId(req.getPatientId())
                .orElse(null);

        if (entity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MObstetricSummary.patientobstetricsummary_not_found_title, MObstetricSummary.patientobstetricsummary_not_found_details)));
        }

        // Clone for Audit
        ObsSummaryEntity oldEntity = entity.clone();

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
        entity.setGravida(req.getGravida());
        entity.setPara(req.getPara());
        entity.setTotalPretermBirths(req.getTotalPretermBirths());
        entity.setTotalTermBirths(req.getTotalTermBirths());
        entity.setTotalMiscarriages(req.getTotalMiscarriages());
        entity.setTotalAbortions(req.getTotalAbortions());
        entity.setTotalLivingChildren(req.getTotalLivingChildren());
        entity.setEctopic(req.getEctopic());



       /* role.setIsActive(req.getIs_active());
        role.setInactivatedAt(req.getInactivated_at());
        role.setInactivatedReason(req.getInactivated_reason());
        role.setCreatedBy(req.getCreated_by());
        role.setCreatedAt(req.getCreated_at());
        role.setUpdatedBy(req.getUpdated_by());
        role.setUpdatedAt(req.getUpdated_at());*/

//        entity.setUpdater(actor.getId(), actor.getUsername());


        // Save
        ObsSummaryEntity obsSummaryEntity = obstetricSummaryRepo.save(entity);

        // Audit Changes
        auditHelperService.auditUpdates(obsSummaryEntity, oldEntity, actor);
        return ResEither.value(obsSummaryEntity);
    }
}
