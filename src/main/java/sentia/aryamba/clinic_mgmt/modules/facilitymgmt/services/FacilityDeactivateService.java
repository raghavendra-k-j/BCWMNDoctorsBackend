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
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MFacility;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

import java.time.LocalDateTime;

/**
 * Service for Facility Deactivation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class FacilityDeactivateService {

    private final FacilityRepo facilityRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final FacilityDtoMapper facilityDtoMapper;

    /**
     * Handles the deactivation of a facility with a specified reason.
     * Code Review: COMPLETED
     */
    @Transactional
    public FacilityDetails deactivateFacility(
            @NotNull CurrentStaff actor,
            @NotNull Long facilityId,
            @NotNull @Valid DeactivateEntityReq req
    ) {
        // Permission Check
        if (!actor.isSuperAdmin()) {
            throw failDeactivateFacility(HttpError.forbidden(ms.get(MError.forbidden, "facility", "deactivate")));
        }

        // Fetch Facility
        FacilityEntity facility = facilityRepo.findById(facilityId)
                .orElseThrow(() -> failDeactivateFacility(HttpError.notFound(ms.get(MFacility.common_facility_not_found_detail))));

        // If already inactive, throw error
        if (Boolean.FALSE.equals(facility.getIsActive())) {
            throw failDeactivateFacility(HttpError.conflict(ms.get(MFacility.deactivate_facility_already_inactive_detail)));
        }

        FacilityEntity oldEntity = facility.clone();

        // Perform Deactivation
        facility.setIsActive(false);
        facility.setInactivatedAt(LocalDateTime.now());
        facility.setInactivatedReason(req.getReason());

        facility.setUpdatedBy(Long.valueOf(actor.getActorId()));
        facility.setUpdatedAt(LocalDateTime.now());

        facility = facilityRepo.save(facility);
        auditHelperService.auditUpdates(facility, oldEntity, actor);

        return facilityDtoMapper.mapToDetails(facility);
    }

    private HttpException failDeactivateFacility(HttpError error) {
        return HttpException.fromError(ms.get(MFacility.deactivate_facility_failed_title), error);
    }
}
