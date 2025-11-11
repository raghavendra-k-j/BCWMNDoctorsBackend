package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.BranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;

@Service
@Slf4j
@RequiredArgsConstructor
public class FacilityDetailHelper {

    private final FacilityRepo facilityRepo;

    public FacilityDetails buildFacilityDetails(FacilityEntity entity) {
        FacilityDetails details = new FacilityDetails();
        details.setFacilityId(entity.getFacilityId());
        details.setName(entity.getName());
        return details;
    }

    public BranchDetails buildBranchDetails(BranchEntity entity) {
        BranchDetails details = new BranchDetails();
        details.setBranchId(entity.getBranchId());
        details.setFacilityId(entity.getFacilityId());
        details.setName(entity.getName());
        return details;
    }

    public FacilityBranch buildFacilityBranch(FacilityEntity facilityEntity, BranchEntity branchEntity) {
        FacilityBranch facilityBranch = new FacilityBranch();
        facilityBranch.setFacility(buildFacilityDetails(facilityEntity));
        facilityBranch.setBranch(buildBranchDetails(branchEntity));
        return facilityBranch;
    }

}
