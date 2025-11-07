package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableActivatableEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.RoleConst;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = RoleConst.TBL_ROLE)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RoleEntity extends AuditableActivatableEntity implements AuditTrackable<RoleEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = RoleConst.COL_ID, nullable = false)
    private Long id;

    @Column(name = RoleConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = RoleConst.COL_BRANCH_ID, nullable = false)
    private Long branchId;

    @Column(name = RoleConst.COL_TYPE, nullable = false, length = RoleConst.TYPE_MAX_LEN)
    private RoleType type;

    @Column(name = RoleConst.COL_IS_DEFAULT)
    private Boolean isDefault;

    @Column(name = RoleConst.COL_NAME, nullable = false, length = RoleConst.NAME_MAX_LEN)
    private String name;

    @Lob
    @Column(name = RoleConst.COL_DESCRIPTION, length = RoleConst.DESCRIPTION_MAX_LEN)
    private String description;

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (isDefault == null) isDefault = Boolean.FALSE;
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
        return this.id.toString();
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