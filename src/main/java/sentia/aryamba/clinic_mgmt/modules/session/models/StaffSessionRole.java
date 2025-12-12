package sentia.aryamba.clinic_mgmt.modules.session.models;

/**
 * Represents the role and permissions associated with the current Staff session.
 * Encapsulates the Staff's role information and their specific list of permissions.
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StaffSessionRole {
    private RoleBase role;
    private List<String> permissions;
}
