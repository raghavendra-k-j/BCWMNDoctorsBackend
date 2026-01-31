package sentia.aryamba.clinic_mgmt.modules.session.models;


import lombok.AllArgsConstructor;
import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;

import java.util.List;

/**
 * DTO model representing the role and permissions of a staff member in a session.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public class StaffSessionRole {
    private RoleBase role;
    private List<String> permissions;
    private Boolean isSuperAdmin;
}
