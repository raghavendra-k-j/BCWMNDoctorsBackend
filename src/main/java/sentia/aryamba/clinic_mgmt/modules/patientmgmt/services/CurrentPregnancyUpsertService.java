package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MCurrentPregnancy;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@Service
@RequiredArgsConstructor
public class CurrentPregnancyUpsertService {

    private final CurrentPregnancyRepo currentPregnancyRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final CurrentPregnancyHelper currentPregnancyHelper;

    public CurrentPregnancyDetails updateCurrentPregnancy(CurrentStaff actor, CurrentPregnancyReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getPatientId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Do Update
        ResEither<HttpError, CurrentPregnancyEntity> updateEither = doUpdateCurrentPregnancy(actor, req);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MCurrentPregnancy.update_patientpregnancy_failed_title), updateEither.getError());
        }

        // Build and Return patient Detail
        CurrentPregnancyEntity currentPregnancyEntity = updateEither.getValue();
        return currentPregnancyHelper.buildCurrentPreg(currentPregnancyEntity);
    }


    private ResEither<HttpError, CurrentPregnancyEntity> doUpdateCurrentPregnancy(CurrentStaff actor, CurrentPregnancyReq req) {
        // Fetch Existing patient
        CurrentPregnancyEntity entity = currentPregnancyRepo
                .findByPatientIdAndPatientPregId(req.getPatientId(),req.getPatientPregId())
                .orElse(null);

        if (entity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MCurrentPregnancy.patientpregnancy_not_found_title, MCurrentPregnancy.patientpregnancy_not_found_details)));
        }

        // Clone for Audit
        CurrentPregnancyEntity oldEntity = entity.clone();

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
        entity.setLmpDate(req.getLmpDate());
        entity.setEndDate(req.getEndDate());
        entity.setEddDate(req.getEddDate());
        entity.setScanEDD(req.getScanEDD());
        entity.setGetstaionAge(req.getGestationAge());
        entity.setOutCome(req.getOutCome());
        entity.setConceptionMode(req.getConceptionMode());



       /* role.setIsActive(req.getIs_active());
        role.setInactivatedAt(req.getInactivated_at());
        role.setInactivatedReason(req.getInactivated_reason());
        role.setCreatedBy(req.getCreated_by());
        role.setCreatedAt(req.getCreated_at());
        role.setUpdatedBy(req.getUpdated_by());
        role.setUpdatedAt(req.getUpdated_at());*/

//        entity.setUpdater(actor.getId(), actor.getUsername());


        // Save
        CurrentPregnancyEntity currentPregnancyEntity = currentPregnancyRepo.save(entity);

        // Audit Changes
        auditHelperService.auditUpdates(currentPregnancyEntity, oldEntity, actor);
        return ResEither.value(currentPregnancyEntity);
    }

}
