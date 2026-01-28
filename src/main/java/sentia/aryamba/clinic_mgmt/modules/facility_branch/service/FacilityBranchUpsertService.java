package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MBranch;
import sentia.aryamba.clinic_mgmt.i18n.MDoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.context.FacilityBranchUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.FacilityBranchRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class FacilityBranchUpsertService {


    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final FacilityBranchHelperService facilityBranchHelperService;
    private final FacilityBranchRepository facilityBranchRepository;
    private final FacilityBranchDetailHelper facilityBranchDetailHelper;

    public FacilityBranchDetails upsertFacilityBranch(CurrentStaff actor, @Valid FacilityBranchUpsertReq req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        FacilityBranchUpsertContext ctx = new FacilityBranchUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getBranchId() != null && req.getBranchId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.BRANCH_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.BRANCH_CREATE);
        }

        // Fetch Active branch for Update
        if (ctx.isUpdate()) {
            FacilityBranch existingBranch = facilityBranchHelperService.findActiveByIdInScopeOrThrow(actor, req.getFacilityId(),req.getBranchId());
            ctx.setExistingFacilityBranch(existingBranch);
        }

        // Do Update
        ResEither<HttpError, FacilityBranch> upsertEither = doUpdateBranch(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MBranch.update_branch_failed_title) : ms.get(MBranch.create_branch_failed);
            throw HttpException.fromError(title, upsertEither.getError());
        }


        // Build and Return patient Detail
        FacilityBranch savedEntity = upsertEither.getValue();

        return facilityBranchDetailHelper.buildBranchDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, FacilityBranch> doUpdateBranch(CurrentStaff actor, FacilityBranchUpsertReq req, FacilityBranchUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        var validationError = performUniquenessValidation(req, ctx);
        if (validationError != null) {
            return ResEither.error(validationError);
        }

        // Build the Branch Entity
        FacilityBranch oldBranchEntity = ctx.isUpdate() ? ctx.getExistingFacilityBranch().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        FacilityBranch branchEntity = buildBranchEntity(req, ctx);

        // Persist Patient Entity
        branchEntity = facilityBranchRepository.save(branchEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(branchEntity, oldBranchEntity, actor);
        }

        return ResEither.value(branchEntity);
    }


    // Build Patient Entity from Request and Context
    private FacilityBranch buildBranchEntity(FacilityBranchUpsertReq req, FacilityBranchUpsertContext ctx) {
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
            boolean exists = facilityBranchRepository
                    .existsByFacilityIdAndBranchIdAndIsActiveTrue(req.getFacilityId(), req.getBranchId());

            if (exists) {
                return HttpError.conflict(ms.get(MDoctorAvailability.doctoravailability_exists_for_selecteddates_details));

            }
        }

        return null;
    }

    public FacilityBranchDetails deleteBranch(CurrentStaff actor, Long facilityId, Long branchId, String reason) {
        // Permission Check
        staffAccessService.checkPermission(actor, Permissions.BRANCH_DELETE);

//         Sanitize reason
        reason = StringUtils.trimToNull(reason);

        // Fetch Facility branch
       FacilityBranch facilityBranch = facilityBranchRepository.findByFacilityIdAndBranchIdAndIsActiveTrue(facilityId,branchId);
            var entity = facilityBranch;

            // If already inactive, silently return Facility holiday details


            // Clone old entity for audit
        FacilityBranch oldEntity = entity.clone();

            // Deactivate
            LocalDateTime now = LocalDateTime.now();
            entity.setIsActive(false);
            entity.setInactivatedAt(now);
            entity.setInactiveReason(reason);
            entity.setUpdatedBy(actor.getId());;

            // Persist branch
            entity = facilityBranchRepository.save(entity);

            // TODO: Cascade deactivation to related entities if needed

            // Audit Changes
            auditHelperService.auditUpdates(entity, oldEntity, actor);



            // Build and Return branch Details
        return facilityBranchDetailHelper.buildBranchDetailsFromEntity(facilityBranch);

    }
}