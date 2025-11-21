package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityUpdateReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

/**
 * Handles Facility Update operations for facility management.
 */
@Service
@RequiredArgsConstructor
@Validated
public class FacilityUpsertService {

    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final FacilityRepo facilityRepo;
    private final FacilityDetailsHelper facilityDetailsHelper;
    private final FacilityHelper facilityHelper;

    @SneakyThrows
    @Transactional
    public FacilityDetails updateFacility(@NotNull CurrentStaff actor, @NotNull Long facilityId, @Valid FacilityUpdateReq req) {
        staffAccessService.checkPermission(actor, Permissions.FACILITY_SETTINGS_EDIT);
        StringTrimmer.trimAllStrings(req);
        FacilityEntity existing = facilityHelper.findByIdAndScopeOrThrow(actor, facilityId);
        return applyUpdatesAndSave(actor, existing, req);
    }

    private FacilityDetails applyUpdatesAndSave(@NotNull CurrentStaff actor, @NotNull FacilityEntity existing, @Valid FacilityUpdateReq req) {
        FacilityEntity oldEntity = new FacilityEntity();
        oldEntity.setFacilityId(existing.getFacilityId());
        oldEntity.setFacilityCode(existing.getFacilityCode());
        oldEntity.setName(existing.getName());
        oldEntity.setType(existing.getType());
        oldEntity.setLogoUrl(existing.getLogoUrl());
        oldEntity.setAddressLine1(existing.getAddressLine1());
        oldEntity.setAddressLandmark(existing.getAddressLandmark());
        oldEntity.setCity(existing.getCity());
        oldEntity.setState(existing.getState());
        oldEntity.setPincode(existing.getPincode());
        oldEntity.setCountry(existing.getCountry());
        oldEntity.setPhone(existing.getPhone());
        oldEntity.setWebsite(existing.getWebsite());
        oldEntity.setEmail(existing.getEmail());
        oldEntity.setIsActive(existing.getIsActive());
        oldEntity.setActivatedAt(existing.getActivatedAt());
        oldEntity.setInactivatedAt(existing.getInactivatedAt());
        oldEntity.setInactivatedReason(existing.getInactivatedReason());
        oldEntity.setCreatedBy(existing.getCreatedBy());
        oldEntity.setCreatedAt(existing.getCreatedAt());
        oldEntity.setUpdatedBy(existing.getUpdatedBy());
        oldEntity.setUpdatedAt(existing.getUpdatedAt());

        existing.setName(req.getName());
        existing.setType(req.getType());
        existing.setAddressLine1(req.getAddressLine1());
        existing.setAddressLandmark(req.getAddressLandmark());
        existing.setCity(req.getCity());
        existing.setState(req.getState());
        existing.setPincode(req.getPincode());
        existing.setCountry(req.getCountry());
        existing.setPhone(req.getPhone());
        existing.setWebsite(req.getWebsite());
        existing.setEmail(req.getEmail());
        existing.setUpdatedBy(actor.getId());
        existing.setUpdatedAt(LocalDateTime.now());

        FacilityEntity updated = facilityRepo.save(existing);
        auditHelperService.auditUpdates(updated, oldEntity, actor);

        return facilityDetailsHelper.buildFacilityDetailsFromEntity(updated);
    }
}
