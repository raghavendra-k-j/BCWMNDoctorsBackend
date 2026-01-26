package sentia.aryamba.clinic_mgmt.modules.facility_branch.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class FacilityBranchUpsertReq {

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
