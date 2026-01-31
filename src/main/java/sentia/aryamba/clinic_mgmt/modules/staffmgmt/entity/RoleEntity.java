package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.RoleConst;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = RoleConst.TBL_ROLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RoleEntity implements AuditTrackable<RoleEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = RoleConst.COL_ROLE_ID)
    private Long roleId;

    @Column(name = RoleConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = RoleConst.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = RoleConst.COL_TYPE, length = RoleConst.TYPE_MAX_LEN)
    private RoleType type;

    @Column(name = RoleConst.COL_IS_DEFAULT)
    private Boolean isDefault;

    @Column(name = RoleConst.COL_IS_SUPER_ADMIN)
    private Boolean isSuperAdmin;

    @Column(name = RoleConst.COL_NAME, length = RoleConst.NAME_MAX_LEN)
    private String name;

    @Lob
    @Column(name = RoleConst.COL_DESCRIPTION, length = RoleConst.DESCRIPTION_MAX_LEN)
    private String description;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON, length = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT, nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;


    @PrePersist
    protected void onCreate() {
        if (isDefault == null) isDefault = Boolean.FALSE;
        if (isActive == null) isActive = Boolean.TRUE;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(RoleEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    @JsonIgnore
    public String getAuditRecordId() {
        return this.roleId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return RoleConst.TBL_ROLE;
    }

    @Override
    public RoleEntity clone() {
        try {
            return (RoleEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}