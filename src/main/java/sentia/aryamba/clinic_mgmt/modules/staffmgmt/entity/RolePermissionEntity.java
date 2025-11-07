// RolePermissionEntity.java
package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.PermissionConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.RolePermissionConst;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
        name = RolePermissionConst.TBL_STAFF_ROLE_PERMISSION,
        uniqueConstraints = {
                @UniqueConstraint(
                        name = RolePermissionConst.UK_STAFF_ROLE_PERMISSION,
                        columnNames = {
                                RolePermissionConst.COL_ROLE_ID,
                                RolePermissionConst.COL_PERMISSION_ID
                        }
                )
        }
)
public class RolePermissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = RolePermissionConst.COL_ID, nullable = false)
    private Long id;

    @Column(name = RolePermissionConst.COL_ROLE_ID, nullable = false)
    private Long roleId;

    @Column(name = RolePermissionConst.COL_PERMISSION_ID, length = PermissionConst.ID_MAX_LEN, nullable = false)
    private String permissionId;
}
