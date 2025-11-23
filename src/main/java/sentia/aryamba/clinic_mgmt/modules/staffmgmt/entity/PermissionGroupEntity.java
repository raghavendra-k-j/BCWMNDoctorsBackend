package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.PermissionGroupConst;

@Entity
@Table(name = PermissionGroupConst.TBL_PERMISSION_GROUP)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PermissionGroupEntity {

    @Id
    @Column(name = PermissionGroupConst.COL_PERMISSION_GROUP_ID, length = PermissionGroupConst.PERMISSION_GROUP_ID_MAX_LEN)
    private String permissionGroupId;

    @Column(name = PermissionGroupConst.COL_NAME, length = PermissionGroupConst.NAME_MAX_LEN)
    private String name;

    @Column(name = PermissionGroupConst.COL_DISPLAY_ORDER)
    private Integer displayOrder;

    @PrePersist
    public void prePersist() {
        if (this.displayOrder == null) {
            this.displayOrder = 0;
        }
    }
}
