package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Code Review: COMPLETED
 * */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptBranchInfo {
    private Long branchId;
    private Long facilityId;
    private String name;
}
