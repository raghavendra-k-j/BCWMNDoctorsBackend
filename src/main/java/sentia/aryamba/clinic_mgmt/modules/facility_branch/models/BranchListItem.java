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
 * Dto for Representing List of branches
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class BranchListItem {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    private BranchType type;
    private String name;
    private String city;
    private String contactNumber;

    private Boolean isActive;

    private LocalDateTime createdAt;
}
