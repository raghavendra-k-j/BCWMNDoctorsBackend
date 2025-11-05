package sentia.aryamba.clinic_mgmt.modules.usermgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.RoleType;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LookupRolesReq {
    private String searchQuery;
    private Boolean isActive;
    private Set<RoleType> types;
}
