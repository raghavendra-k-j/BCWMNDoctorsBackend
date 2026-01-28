package sentia.aryamba.clinic_mgmt.modules.facility_branch.dto;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;

import java.time.LocalDateTime;

@Setter
@Getter
public class FacilityBranchDetails {

    private Long branchId;
    private Long facilityId;
    private String branchName;
    private String branchType;
    private String branchLogo;
    private String branchAddressLine1;
    private String branchAddressLandmark;
    private String branchCity;
    private String branchState;
    private String branchPincode;
    private String branchCountry;
    private String branchContactNumber;
    private String branchWebsite;
    private String branchEmail;
    private Boolean branchIsActive = true;
    private LocalDateTime branchInactivatedAt;
    private String branchInactiveReason;


    // Entity → DTO
    public static FacilityBranchDetails toDTO(FacilityBranch entity) {
        if (entity == null) return null;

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
