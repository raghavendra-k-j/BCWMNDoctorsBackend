package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.services;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorAvailability;
import sentia.aryamba.clinic_mgmt.i18n.MMedicalHistory;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.MedicalHistoryMasterUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.entity.MedicalHistoryMaster;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterUpsertRequest;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.repository.MedicalHistoryMasterRepoistory;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

@Service
@RequiredArgsConstructor
public class MedicalHistoryMasterUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final MedicalHistoryMasterHelperService medicalHistoryMasterHelperService;
    private final MedicalHistoryMasterRepoistory medicalHistoryMasterRepoistory;
    private final MedicalHistoryMasterDetailHelper medicalHistoryMasterDetailHelper;

    public MedicalHistoryMasterDetails upsertMedicalHistoryMaster(CurrentStaff actor, @Valid MedicalHistoryMasterUpsertRequest req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        MedicalHistoryMasterUpsertContext ctx = new MedicalHistoryMasterUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getMedicalHistoryMasterId() != null && req.getMedicalHistoryMasterId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.MASTER_DATA_MEDICAL_HISTORY_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.MASTER_DATA_MEDICAL_HISTORY_CREATE);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            MedicalHistoryMaster existingMedicalHistory = medicalHistoryMasterHelperService.findActiveByIdInScopeOrThrow(actor, req.getMedicalHistoryMasterId());
            ctx.setExistingMedicalHistoryMaster(existingMedicalHistory);
        }

        // Do Update
        ResEither<HttpError, MedicalHistoryMaster> upsertEither = doUpdatePatient(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MMedicalHistory.update_patientmedicalhistory_failed_title) : ms.get(MMedicalHistory.create_patientmedicalhistory_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }



        // Build and Return patient Detail
        MedicalHistoryMaster savedEntity = upsertEither.getValue();

        return medicalHistoryMasterDetailHelper.buildPatientDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, MedicalHistoryMaster> doUpdatePatient(CurrentStaff actor, MedicalHistoryMasterUpsertRequest req, MedicalHistoryMasterUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req,ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }

        // Build the Patient Entity
        MedicalHistoryMaster oldPatientEntity = ctx.isUpdate() ? ctx.getExistingMedicalHistoryMaster().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        MedicalHistoryMaster patientEntity = buildPatientEntity(req, ctx);

        // Persist Patient Entity
        patientEntity = medicalHistoryMasterRepoistory.save(patientEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(patientEntity, oldPatientEntity, actor);
        }

        return ResEither.value(patientEntity);
    }


    // Build Patient Entity from Request and Context
    private MedicalHistoryMaster buildPatientEntity(MedicalHistoryMasterUpsertRequest req, MedicalHistoryMasterUpsertContext ctx) {
        MedicalHistoryMaster entity = ctx.isUpdate() ? ctx.getExistingMedicalHistoryMaster() : new MedicalHistoryMaster();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
            entity.setCategory(req.getCategory()); // TODO: Remove it once branch logic is clear
        }
        entity.setUpdatedBy(actor.getId());;
        entity.setName(req.getName());
        entity.setInputType(req.getInputType());
        entity.setOptions(req.getOptions());
        entity.setDisplayDefault(req.getDisplayDefault());
        entity.setDisplayOrder(req.getDisplayOrder());


        return entity;
    }

    private HttpError performUniquenessValidation(MedicalHistoryMasterUpsertRequest req, MedicalHistoryMasterUpsertContext ctx) {

        if(!ctx.isUpdate()) {
            boolean exists = medicalHistoryMasterRepoistory
                    .existsByCategoryAndName(req.getCategory(), req.getName());

            if (exists) {
                return HttpError.conflict(ms.get(MDoctorAvailability.doctoravailability_exists_for_selecteddates_details));

            }
        }

        return null;
    }
}
