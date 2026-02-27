package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.PermissionConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.RolePermissionConst;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = RolePermissionConst.TBL_STAFF_ROLE_PERMISSION)
public class RolePermissionEntity implements AuditTrackable<RolePermissionEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = RolePermissionConst.ROLE_PERMISSION_ID)
    private Long rolePermissionId;

    @Column(name = RolePermissionConst.COL_ROLE_ID)
    private Long roleId;

    @Column(name = RolePermissionConst.COL_PERMISSION_ID, length = PermissionConst.ID_MAX_LEN)
    private String permissionId;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
    }


    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }


    @Override
    public List<AuditValue> getAuditData(RolePermissionEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return this.rolePermissionId.toString();
    }

    @Override
    public String getTableName() {
        return RolePermissionConst.TBL_STAFF_ROLE_PERMISSION;
    }

    @Override
    public RolePermissionEntity clone() {
        try {
            return (RolePermissionEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
