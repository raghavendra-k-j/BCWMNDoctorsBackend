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
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityUpdateReq;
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
}