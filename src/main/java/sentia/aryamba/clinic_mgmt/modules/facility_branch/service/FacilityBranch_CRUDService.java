package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import org.springframework.data.domain.Page;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranch_SearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;

public interface FacilityBranch_CRUDService {
    FacilityBranch createFacilityBranch(FacilityBranch branch);
    FacilityBranch updateFacilityBranch(Integer id, FacilityBranch branch);
    FacilityBranch getFacilityBranch_ById(Integer id);
    void delete(Integer id,String updatedBy);
    Page<FacilityBranch> getAllFacilityBranches(int page, int size,String sortBy, String direction);

}
