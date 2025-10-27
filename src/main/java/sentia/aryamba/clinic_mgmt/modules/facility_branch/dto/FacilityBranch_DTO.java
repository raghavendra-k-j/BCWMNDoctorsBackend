package sentia.aryamba.clinic_mgmt.modules.facility_branch.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

@Setter
@Getter

public class FacilityBranch_DTO {

    @Schema(description = "branchId ID (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = Access.READ_ONLY)

        private Integer branchId;
        private Integer facilityId;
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
        private Boolean branchIsActive;
        private LocalDateTime branchActivatedAt;
        private LocalDateTime branchInactivatedAt;
        private String branchInactiveReason;
        private String createdBy;
        private LocalDateTime createdDate;
        private String updatedBy;
        private LocalDateTime updatedDate;
}

