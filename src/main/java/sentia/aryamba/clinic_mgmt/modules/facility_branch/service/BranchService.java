package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchResponse;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.FacilityBranchRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class BranchService {

    FacilityBranchRepository facilityBranchRepository;

    public List<FacilityBranchResponse> getBranchesByFacility(Long facilityId) {
        return facilityBranchRepository
                .findByFacilityIdAndIsActiveTrue(facilityId)
                .stream()
                .map(b -> new FacilityBranchResponse(
                        b.getBranchId(),
                        b.getBranchName(),
                        b.getBranchType(),
                        b.getBranchCity(),
                        b.getIsActive()
                ))
                .toList();
    }
}
