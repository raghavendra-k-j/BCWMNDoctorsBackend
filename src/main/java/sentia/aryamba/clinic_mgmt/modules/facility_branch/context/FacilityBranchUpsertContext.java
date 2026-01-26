package sentia.aryamba.clinic_mgmt.modules.facility_branch.context;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@Setter
@Getter
public class FacilityBranchUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private FacilityBranch existingFacilityBranch;
}
