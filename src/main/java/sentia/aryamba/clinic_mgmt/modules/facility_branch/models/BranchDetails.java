package sentia.aryamba.clinic_mgmt.modules.facility_branch.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.BranchType;

import java.time.LocalDateTime;

/**
 * Dto for representing detailed information about a facility branch.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BranchDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    private BranchType type;

    private String name;
    private String logo;

    private String addressLine1;
    private String addressLandmark;
    private String city;
    private String state;
    private String pincode;
    private String country;

    private String contactNumber;
    private String website;
    private String email;

    private Boolean isActive;
    private LocalDateTime activatedAt;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
