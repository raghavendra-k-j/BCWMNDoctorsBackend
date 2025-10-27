package sentia.aryamba.clinic_mgmt.modules.facility_branch.dto;



import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;

public class FacilityBranch_ResponseDto {

    // Entity → DTO
    public static FacilityBranch_DTO toDTO(FacilityBranch facilityBranch) {
        if (facilityBranch == null) return null;

        FacilityBranch_DTO dto = new FacilityBranch_DTO();
        dto.setFacilityId(facilityBranch.getFacilityId());
        dto.setBranchId(facilityBranch.getBranchId());
        dto.setBranchType(facilityBranch.getBranchType());
        dto.setBranchLogo(facilityBranch.getBranchLogo());
        dto.setBranchAddressLine1(facilityBranch.getBranchAddressLine1());
        dto.setBranchAddressLandmark(facilityBranch.getBranchAddressLandmark());
        dto.setBranchCity(facilityBranch.getBranchCity());
        dto.setBranchState(facilityBranch.getBranchState());
        dto.setBranchPincode(facilityBranch.getBranchPincode());
        dto.setBranchCountry(facilityBranch.getBranchCountry());
        dto.setBranchContactNumber(facilityBranch.getBranchContactNumber());
        dto.setBranchWebsite(facilityBranch.getBranchWebsite());
        dto.setBranchEmail(facilityBranch.getBranchEmail());
        dto.setBranchIsActive(facilityBranch.getBranchIsActive());
        dto.setBranchActivatedAt(facilityBranch.getBranchActivatedAt());
        dto.setBranchInactivatedAt(facilityBranch.getBranchInactivatedAt());
        dto.setBranchInactiveReason(facilityBranch.getBranchInactiveReason());
        dto.setCreatedBy(facilityBranch.getCreatedBy());
        dto.setCreatedDate(facilityBranch.getCreatedDate());
        dto.setUpdatedBy(facilityBranch.getUpdatedBy());
        dto.setUpdatedDate(facilityBranch.getUpdatedDate());

        return dto;

    }
    
    // DTO → Entity
    public static FacilityBranch toEntity(FacilityBranch_DTO dto, boolean isCreate) {
        if (dto == null) return null;

        FacilityBranch facilityBranch = new FacilityBranch();

        // Only set ID if it's NOT a create operation
        if (!isCreate) {
            facilityBranch.setBranchId(facilityBranch.getBranchId());
        }else
            facilityBranch.setBranchId(null);

        facilityBranch.setFacilityId(dto.getFacilityId());
        facilityBranch.setBranchType(dto.getBranchType());
        facilityBranch.setBranchLogo(dto.getBranchLogo());
        facilityBranch.setBranchAddressLine1(dto.getBranchAddressLine1());
        facilityBranch.setBranchAddressLandmark(dto.getBranchAddressLandmark());
        facilityBranch.setBranchCity(dto.getBranchCity());
        facilityBranch.setBranchState(dto.getBranchState());
        facilityBranch.setBranchPincode(dto.getBranchPincode());
        facilityBranch.setBranchCountry(dto.getBranchCountry());
        facilityBranch.setBranchContactNumber(dto.getBranchContactNumber());
        facilityBranch.setBranchWebsite(dto.getBranchWebsite());
        facilityBranch.setBranchEmail(dto.getBranchEmail());
        facilityBranch.setBranchIsActive(dto.getBranchIsActive());
        facilityBranch.setBranchActivatedAt(dto.getBranchActivatedAt());
        facilityBranch.setBranchInactivatedAt(dto.getBranchInactivatedAt());
        facilityBranch.setBranchInactiveReason(dto.getBranchInactiveReason());
        facilityBranch.setCreatedBy(dto.getCreatedBy());
        facilityBranch.setUpdatedBy(dto.getUpdatedBy());

        return facilityBranch;
    }
}

