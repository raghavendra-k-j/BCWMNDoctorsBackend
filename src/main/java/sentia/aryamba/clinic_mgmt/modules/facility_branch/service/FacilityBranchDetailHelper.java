package sentia.aryamba.clinic_mgmt.modules.facility_branch.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.repository.FacilityBranchRepository;

@Service
@RequiredArgsConstructor
public class FacilityBranchDetailHelper {

    private final FacilityBranchRepository facilityBranchRepository;

    public FacilityBranchDetails buildBranchDetailsFromEntity(FacilityBranch entity) {
        if (entity == null) {
            return null;
        }
        FacilityBranchDetails details = new FacilityBranchDetails();

        // IDs
        details.setBranchId(entity.getBranchId());
       details.setFacilityId(entity.getFacilityId());
        details.setBranchName(entity.getBranchName());
        details.setBranchType(entity.getBranchType());
        details.setBranchAddressLine1(entity.getBranchAddressLine1());
        details.setBranchAddressLandmark(entity.getBranchAddressLandmark());
        details.setBranchCity(entity.getBranchCity());

        details.setBranchState(entity.getBranchState());
        details.setBranchPincode(entity.getBranchPincode());
        details.setBranchCountry(entity.getBranchCountry());
        details.setBranchContactNumber(entity.getBranchContactNumber());
        details.setBranchWebsite(entity.getBranchWebsite());
        details.setBranchEmail(entity.getBranchEmail());
        details.setBranchIsActive(entity.getIsActive());
        details.setBranchInactiveReason(entity.getInactiveReason());
        details.setBranchInactivatedAt(entity.getInactivatedAt());
        details.setBranchLogo(entity.getBranchLogo());

        return details;
    }

    public FacilityBranchDetails buildScopedFacilityBranchDetailsById(Long facilityId, Long branchId) {
        if (  facilityId == null) {
            return null;
        }
        FacilityBranch currentFacilityBranchOpt =
                facilityBranchRepository.findByFacilityIdAndBranchIdAndIsActiveTrue(facilityId,branchId);

        if(currentFacilityBranchOpt != null)
        return mapToDetails(currentFacilityBranchOpt);
        else
            return null;
       /* return currentNonWorkingOpt.stream()
                .map(this::mapToNonWorkingDetails)
                .collect(Collectors.toList());*/

    }


    private FacilityBranchDetails mapToDetails(FacilityBranch entity) {
        FacilityBranchDetails dto = new FacilityBranchDetails();

        dto.setBranchId(entity.getBranchId());
        dto.setFacilityId(entity.getFacilityId());
        dto.setBranchName(entity.getBranchName());
        dto.setBranchLogo(entity.getBranchLogo());
        dto.setBranchAddressLandmark(entity.getBranchAddressLandmark());
        dto.setBranchAddressLine1(entity.getBranchAddressLine1());
        dto.setBranchType(entity.getBranchType());
        dto.setBranchCountry(entity.getBranchCountry());
        dto.setBranchCity(entity.getBranchCity());
        dto.setBranchState(entity.getBranchState());
        dto.setBranchEmail(entity.getBranchEmail());
        dto.setBranchContactNumber(entity.getBranchContactNumber());
        dto.setBranchPincode(entity.getBranchPincode());
        dto.setBranchWebsite(entity.getBranchWebsite());



        return dto;
    }

}
