package sentia.aryamba.clinic_mgmt.modules.facility_branch.dto;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;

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
}
