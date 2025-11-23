package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoleBase {
    private Long roleId;
    private RoleType type;
    private Boolean isDefault;
    private String name;
}
