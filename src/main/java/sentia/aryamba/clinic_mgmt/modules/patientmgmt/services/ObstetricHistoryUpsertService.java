package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MObstetricHistory;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObstetricHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class ObstetricHistoryUpsertService {

    private final ObstetricHistoryRepo obstetricHistoryRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final ObstetricHistoryHelper obstetricHistoryHelper;
    
    
    public ObstetricHistoryDetails updateObstetricHistory(CurrentStaff actor, ObstetricHistoryReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getPatientId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Do Update
        ResEither<HttpError, ObstetricHistoryEntity> updateEither = doUpdateObstetricHistory(actor, req);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MObstetricHistory.update_patientObstetrichistory_failed_title), updateEither.getError());
        }

        // Build and Return patient Detail
        ObstetricHistoryEntity updatedObstetricHistory = updateEither.getValue();
        return obstetricHistoryHelper.buildObstetricHistory(updatedObstetricHistory);
    }

    private ResEither<HttpError, ObstetricHistoryEntity> doUpdateObstetricHistory(CurrentStaff actor, ObstetricHistoryReq req) {
        // Fetch Existing patient
//        ObstetricHistoryEntity entity = obstetricHistoryRepo
//                .findByPatientIdAndPregnancyNo(req.getPatientId(),req.getPregnancyNo());

        ObstetricHistoryEntity entity = obstetricHistoryRepo
                .findByPatientIdAndPregnancyNo(req.getPatientId(),req.getPregnancyNo())
                .orElse(null);

        if (entity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MObstetricHistory.patientObstetrichistory_not_found_title, MObstetricHistory.patientObstetrichistory_not_found_details)));
        }

        // Clone for Audit
        ObstetricHistoryEntity oldEntity = entity.clone();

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
        /*entity.setPregnancyYear(req.getGravida());
        entity.setPara(req.getPara());
        entity.setTotalPretermBirths(req.getTotalPretermBirths());
        entity.setTotalTermBirths(req.getTotalTermBirths());
        entity.setTotalMiscarriages(req.getTotalMiscarriages());
        entity.setTotalAbortions(req.getTotalAbortions());
        entity.setTotalLivingChildren(req.getTotalLivingChildren());*/

//        entity.setObstetricHistoryId(req.getPregnancyNo());
//        entity.setBranchId(req.getb());
        entity.setPatientId(req.getPatientId());
        entity.setPregnancyNo(req.getPregnancyNo());
        entity.setPregnancyYear(req.getPregnancyYear());
//        entity.setPregnancyOutcome(req.getPregnancyOutcome());
//        entity.setModeOfDelivery(req.getModeOfDelivery());
        entity.setGestationalAge(req.getGestationalAge());
//        entity.setBabyGender(req.getBabyGender());
//        entity.setBabyWeight(req.getBabyWeight());
        entity.setRisks(req.getRisks());
        entity.setRemarks(req.getRemarks());

      /*  entity.setCreatedAt(req.getCreatedAt());
        entity.setUpdatedAt(req.getUpdatedAt());

        Long createdById = req.getCreatedBy();
        Long updatedById = req.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

        Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

        entity.setCreator(createdById != null ? actors.get(createdById) : null);
        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null)*/



       /* role.setIsActive(req.getIs_active());
        role.setInactivatedAt(req.getInactivated_at());
        role.setInactivatedReason(req.getInactivated_reason());
        role.setCreatedBy(req.getCreated_by());
        role.setCreatedAt(req.getCreated_at());
        role.setUpdatedBy(req.getUpdated_by());
        role.setUpdatedAt(req.getUpdated_at());*/

//        entity.setUpdater(actor.getId(), actor.getUsername());


        // Save
        ObstetricHistoryEntity obsHistoryEntity = obstetricHistoryRepo.save(entity);

        // Audit Changes
        auditHelperService.auditUpdates(obsHistoryEntity, oldEntity, actor);
        return ResEither.value(obsHistoryEntity);
    }
}
