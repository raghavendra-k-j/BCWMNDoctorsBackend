package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.PermissionConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.RoleTypePermissionConst;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = RoleTypePermissionConst.TBL_ROLE_TYPE_PERMISSION)
public class RoleTypePermissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = RoleTypePermissionConst.COL_ROLE_TYPE_PERMISSION_ID)
    private Long roleTypePermissionId;

    @Column(name = RoleTypePermissionConst.COL_ROLE_TYPE, length = RoleTypePermissionConst.ROLE_TYPE_MAX_LEN)
    @Convert(converter = RoleTypeConverter.class)
    private RoleType roleType;

    @Column(name = RoleTypePermissionConst.COL_PERMISSION_ID, length = PermissionConst.ID_MAX_LEN)
    private String permissionId;

}
