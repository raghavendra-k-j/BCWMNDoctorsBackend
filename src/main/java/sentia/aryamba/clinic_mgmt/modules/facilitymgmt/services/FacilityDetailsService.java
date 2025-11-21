package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

@Service
@RequiredArgsConstructor
@Validated
public class FacilityDetailsService {

    private final FacilityDetailsHelper helper;
    private final StaffAccessService staffActorService;

    public FacilityDetails buildFacilityDetailsFromId(@NotNull CurrentStaff actor, @NotNull Long facilityId) {
        // Check Permission
        staffActorService.checkPermission(actor, Permissions.FACILITY_SETTINGS_VIEW);

        // Build and return Facility Details
        return helper.buildFacilityDetailsFromId(facilityId);
    }
}
