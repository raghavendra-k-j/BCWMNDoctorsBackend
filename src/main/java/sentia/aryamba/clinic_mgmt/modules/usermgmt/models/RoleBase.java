package sentia.aryamba.clinic_mgmt.modules.usermgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.RoleType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RoleBase {
    private Long id;
    private RoleType type;
    private String name;
}
