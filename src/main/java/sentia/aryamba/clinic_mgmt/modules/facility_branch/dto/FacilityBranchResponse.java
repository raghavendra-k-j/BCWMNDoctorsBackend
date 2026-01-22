package sentia.aryamba.clinic_mgmt.modules.facility_branch.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FacilityBranchResponse {

    private Integer branchId;
    private String branchName;
    private String branchType;
    private String branchCity;
    private Boolean isActive;
}
