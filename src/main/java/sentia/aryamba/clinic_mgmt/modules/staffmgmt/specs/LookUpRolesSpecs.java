package sentia.aryamba.clinic_mgmt.modules.staffmgmt.specs;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LookUpRolesSpecs {
    private String searchQuery;
    private Long facilityId;
    private Long branchId;
    private Boolean isActive;
    private Set<RoleType> types;
}