package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MFacilityMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MPatientMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.FacilityUpsertContext;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityUpdateReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.UpsertFacilityRequest;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

/**
 * Service for updating facility information.
 * Handles facility updates with proper validation and audit trails.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class FacilityUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final FacilityRepo facilityRepo;
    private final FacilityDetailsHelper facilityDetailsHelper;
    private final FacilityHelper facilityHelper;
    private final AppMessageSource ms;

    //#region Update Facility

    /**
     * Updates facility information.
     * Requires FACILITY_SETTINGS_EDIT permission.
     *
     * @param actor      The current user performing the action
     * @param facilityId The ID of the facility to update
     * @param req        Facility update request with modified information
     * @return Updated facility details
     * @throws HttpException if update fails due to validation or database errors
     */
    @Transactional
    public FacilityDetails updateFacility(@NotNull CurrentStaff actor, @NotNull Long facilityId, @Valid FacilityUpdateReq req) {
        // Check permissions
        staffAccessService.checkPermission(actor, Permissions.FACILITY_SETTINGS_EDIT);

        // Trim all string fields to null
        StringTrimmer.trimAllStringsToNull(req);

        // Perform the update operation
        var resEither = doUpdateFacility(actor, facilityId, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MFacilityMgmt.update_facility_failed_title), resEither.getError());
        }

        // Build and return updated facility details
        FacilityEntity facilityEntity = resEither.getValue();
        return facilityDetailsHelper.buildFacilityDetailsFromEntity(facilityEntity);
    }

    /**
     * Core logic for updating facility information.
     */
    private ResEither<HttpError, FacilityEntity> doUpdateFacility(CurrentStaff actor, Long facilityId, FacilityUpdateReq req) {
        // Fetch existing facility entity
        FacilityEntity facilityEntity = facilityHelper.findByIdAndScopeOrThrow(actor, facilityId);

        // Clone entity for audit trail
        FacilityEntity oldFacilityEntity = facilityEntity.clone();

        // Update facility fields
        updateFacilityFields(facilityEntity, req, actor);

        // Persist changes
        facilityEntity = facilityRepo.save(facilityEntity);

        // Audit facility changes
        auditHelperService.auditUpdates(facilityEntity, oldFacilityEntity, actor);

        log.info("Facility updated successfully: facilityId={}, actorId={}", facilityId, actor.getId());

        return ResEither.value(facilityEntity);
    }

    //#endregion


    //#region Helpers

    /**
     * Updates facility entity fields with data from the request.
     */
    private void updateFacilityFields(FacilityEntity facilityEntity, FacilityUpdateReq req, CurrentStaff actor) {
        // Basic information
        facilityEntity.setName(req.getName());
        facilityEntity.setType(req.getType());

        // Address information
        facilityEntity.setAddressLine1(req.getAddressLine1());
        facilityEntity.setAddressLandmark(req.getAddressLandmark());
        facilityEntity.setCity(req.getCity());
        facilityEntity.setState(req.getState());
        facilityEntity.setPincode(req.getPincode());
        facilityEntity.setCountry(req.getCountry());

        // Contact information
        facilityEntity.setPhone(req.getPhone());
        facilityEntity.setEmail(req.getEmail());
        facilityEntity.setWebsite(req.getWebsite());
        facilityEntity.setTeleconsultationPhone(req.getTeleconsultationPhone());

        // Audit information
        facilityEntity.setUpdatedBy(actor.getId());
    }

    //#endregion

//    upsert facility
    public FacilityDetails upsertFacility(CurrentStaff actor, @Valid UpsertFacilityRequest req) {
        // Trim All String Fields
        StringTrimmer.trimAllStringsToNull(req);

        // Prepare Context
        FacilityUpsertContext ctx = new FacilityUpsertContext();
        ctx.setActor(actor);
        ctx.setUpdate(req.getFacilityId() != null && req.getFacilityId() != 0);

        // Permission Check
        if (ctx.isUpdate()) {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_AVAILABILITY_EDIT);
        } else {
            staffAccessService.checkPermission(actor, Permissions.DOCTOR_AVAILABILITY_CREATE);
        }

        // Fetch Active facility for Update
        if (ctx.isUpdate()) {
            FacilityEntity existingPatient = facilityHelper.findByIdAndScope(actor, req.getFacilityId());
            ctx.setExistingFacility(existingPatient);
        }

        // Do Update
        ResEither<HttpError, FacilityEntity> upsertEither = doUpdatePatient(actor, req, ctx);
        if (upsertEither.isError()) {
            String title = ctx.isUpdate() ? ms.get(MPatientMgmt.update_patient_failed_title) : ms.get(MPatientMgmt.create_patient_failed_title);
            throw HttpException.fromError(title, upsertEither.getError());
        }



        // Build and Return patient Detail
        FacilityEntity savedEntity = upsertEither.getValue();

        return facilityDetailsHelper.buildFacilityDetailsFromEntity(savedEntity);
    }

    @Transactional
    private ResEither<HttpError, FacilityEntity> doUpdatePatient(CurrentStaff actor, UpsertFacilityRequest req, FacilityUpsertContext ctx) {
        // Perform Db Uniqueness Validation
        /*var validationError = performUniquenessValidation(req);
        if (validationError != null) {
            return ResEither.error(validationError);
        }*/

        // Build the Patient Entity
        FacilityEntity oldPatientEntity = ctx.isUpdate() ? ctx.getExistingFacility().clone() : null;

/*//       26Nov2025 Arpitha
        if(!ctx.isUpdate())
        {
            Long patientId = generateNewPatientId(actor.getBranchId(),actor.getFacilityId());
            req.setPatientId(patientId);
        }*/

        FacilityEntity patientEntity = buildFacilityEntity(req, ctx);

        // Persist Patient Entity
        patientEntity = facilityRepo.save(patientEntity);

        // Audit Changes
        if (ctx.isUpdate()) {
            auditHelperService.auditUpdates(patientEntity, oldPatientEntity, actor);
        }

        return ResEither.value(patientEntity);
    }

    // Build Patient Entity from Request and Context
    private FacilityEntity buildFacilityEntity(UpsertFacilityRequest req, FacilityUpsertContext ctx) {
        FacilityEntity entity = ctx.isUpdate() ? ctx.getExistingFacility() : new FacilityEntity();

        CurrentStaff actor = ctx.getActor();
        if (!ctx.isUpdate()) {
//            entity.setFacilityId(actor.getFacilityId());
//            entity.setFacilityId(actor.getBranchId()); // TODO: Remove it once branch logic is clear
            entity.setCreatedBy(actor.getId());
        }
        entity.setUpdatedBy(actor.getId());
        entity.setFacilityCode(req.getFacilityCode());
        entity.setName(req.getName());
        entity.setType(req.getType());
        entity.setLogoUrl(req.getLogoUrl());
        entity.setCity(req.getCity());
        entity.setCountry(req.getCountry());
        entity.setAddressLine1(req.getAddressLine1());
        entity.setAddressLandmark(req.getAddressLandmark());
        entity.setCity(req.getCity());
        entity.setState(req.getState());
        entity.setPhone(req.getPhone());
        entity.setEmail(req.getEmail());
        entity.setWebsite(req.getWebsite());
        entity.setTeleconsultationPhone(req.getTeleconsultationPhone());
        entity.setPincode(req.getPincode());

        return entity;
    }


}