package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.conveters.LinkedHashSetStringJsonConverter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.PermissionConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.PermissionGroupConst;

import java.util.LinkedHashSet;

@Entity
@Table(name = PermissionConst.TBL_PERMISSION)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PermissionEntity {

    @Id
    @Column(name = PermissionConst.COL_PERMISSION_ID, length = PermissionConst.ID_MAX_LEN)
    private String permissionId;

    @Column(name = PermissionConst.COL_NAME, length = PermissionConst.NAME_MAX_LEN)
    private String name;

    @Column(name = PermissionConst.COL_DESCRIPTION, length = PermissionConst.DESCRIPTION_MAX_LEN)
    private String description;

    @Column(name = PermissionConst.COL_DISPLAY_ORDER)
    private Integer displayOrder;

    @Column(name = PermissionConst.COL_PERMISSION_GROUP_ID, length = PermissionGroupConst.PERMISSION_GROUP_ID_MAX_LEN)
    private String permissionGroupId;

    @Column(name = PermissionConst.COL_IMPLICIT_IDS, columnDefinition = "json")
    @Convert(converter = LinkedHashSetStringJsonConverter.class)
    private LinkedHashSet<String> implicitIds;

    @PrePersist
    public void prePersist() {
        if (this.displayOrder == null) {
            this.displayOrder = 0;
        }
    }
}