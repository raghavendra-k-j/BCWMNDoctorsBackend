package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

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
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.context.FacilityBranchUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.FacilityBranchRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

@Service
@RequiredArgsConstructor
public class FacilityBranchUpsertService {


    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final FacilityBranchHelperService medicalHistoryMasterHelperService;
    private final FacilityBranchRepository medicalHistoryMasterRepoistory;
    private final FacilityBranchDetailHelper medicalHistoryMasterDetailHelper;

    public FacilityBranchDetails upsertMedicalHistoryMaster(CurrentStaff actor, @Valid FacilityBranchUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        FacilityBranchUpsertContext ctx = new FacilityBranchUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getBranchId() != null && req.getBranchId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.MEDICAL_HISTORY_MASTER_CREATE);
        } else {
            staffAccessService.checkPermission(actor, Permissions.MEDICAL_HISTORY_MASTER_EDIT);
        }

        // Fetch Active Patient for Update
        if (ctx.isUpdate()) {
            FacilityBranch existingMedicalHistory = medicalHistoryMasterHelperService.findActiveByIdInScopeOrThrow(actor, req.getFacilityId(),req.getBranchId());
            ctx.setExistingFacilityBranch(existingMedicalHistory);
        }

        // Do Update
        ResEither<HttpError, FacilityBranch> upsertEither = doUpdatePatient(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientMgmt.update_patient_failed_title) : ms.get(MPatientMgmt.create_patient_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }


        // Build and Return patient Detail
        FacilityBranch savedEntity = upsertEither.getValue();

        return medicalHistoryMasterDetailHelper.buildPatientDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, FacilityBranch> doUpdatePatient(CurrentStaff actor, FacilityBranchUpsertReq req, FacilityBranchUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }

        // Build the Patient Entity
        FacilityBranch oldPatientEntity = ctx.isUpdate() ? ctx.getExistingFacilityBranch().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        FacilityBranch patientEntity = buildPatientEntity(req, ctx);

        // Persist Patient Entity
        patientEntity = medicalHistoryMasterRepoistory.save(patientEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(patientEntity, oldPatientEntity, actor);
        }

        return ResEither.value(patientEntity);
    }


    // Build Patient Entity from Request and Context
    private FacilityBranch buildPatientEntity(FacilityBranchUpsertReq req, FacilityBranchUpsertContext ctx) {
        FacilityBranch entity = ctx.isUpdate() ? ctx.getExistingFacilityBranch() : new FacilityBranch();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
            entity.setFacilityId(req.getFacilityId());
            entity.setBranchId(req.getBranchId());
            entity.setCreatedBy(actor.getId());
        }
        entity.setUpdatedBy(actor.getId());
        ;
        entity.setBranchName(req.getBranchName());
        entity.setBranchType(req.getBranchType());
        entity.setBranchAddressLine1(req.getBranchAddressLine1());
        entity.setBranchAddressLandmark(req.getBranchAddressLandmark());
        entity.setBranchCity(req.getBranchCity());

        entity.setBranchState(req.getBranchState());
        entity.setBranchPincode(req.getBranchPincode());
        entity.setBranchCountry(req.getBranchCountry());
        entity.setBranchContactNumber(req.getBranchContactNumber());
        entity.setBranchWebsite(req.getBranchWebsite());
        entity.setBranchEmail(req.getBranchEmail());


        return entity;
    }

    private HttpError performUniquenessValidation(FacilityBranchUpsertReq req, FacilityBranchUpsertContext ctx) {

        if (!ctx.isUpdate()) {
            boolean exists = medicalHistoryMasterRepoistory
                    .existsByFacilityIdAndBranchIdAndIsActiveTrue(req.getFacilityId(), req.getBranchId());

            if (exists) {
                return HttpError.conflict(ms.get(MDoctorAvailability.doctoravailability_exists_for_selecteddates_details));

            }
        }

        return null;
    }
}