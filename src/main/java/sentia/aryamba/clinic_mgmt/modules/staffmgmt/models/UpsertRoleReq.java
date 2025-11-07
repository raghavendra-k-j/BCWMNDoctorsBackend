package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UpsertRoleReq {
    // For update operations
    private Long id;

    // Not allowed to update
    private RoleType type;

    // Can be changed
    private String name;
    private String description;

    //TODO: Add Later
    private Set<String> permissionIds;
}
