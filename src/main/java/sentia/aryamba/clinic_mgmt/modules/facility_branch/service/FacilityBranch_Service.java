package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import org.springframework.data.domain.Page;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranch_SearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;

public interface FacilityBranch_Service {
    Page<FacilityBranch> searchFacilityBranch(FacilityBranch_SearchRequest request);

}
