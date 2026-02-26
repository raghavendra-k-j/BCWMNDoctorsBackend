package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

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
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.MedHistoryMasterOptionConst;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: COMPLETED
 */
@Entity
@Table(name = MedHistoryMasterOptionConst.TBL_MED_HISTORY_MASTER_OPTION)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedHistoryMasterOptionEntity implements AuditTrackable<MedHistoryMasterOptionEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MedHistoryMasterOptionConst.COL_MED_HISTORY_MASTER_OPTION_ID)
    private Long medHistoryMasterOptionId;

    @Column(name = MedHistoryMasterOptionConst.COL_MED_HISTORY_MASTER_ID, nullable = false)
    private Long medHistoryMasterId;

    @Column(name = MedHistoryMasterOptionConst.COL_MHMO_NAME, nullable = false, length = MedHistoryMasterOptionConst.NAME_MAX_LEN)
    private String name;

    @Column(name = MedHistoryMasterOptionConst.COL_MHMO_DISPLAY_ORDER, nullable = false)
    private Integer displayOrder;

    @Column(name = EntityConst.COL_IS_ACTIVE, nullable = false)
    private Boolean isActive;

    @Column(name = EntityConst.COL_ACTIVATED_AT, nullable = false)
    private LocalDateTime activatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON, length = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactiveReason;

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
        if (isActive == null) isActive = true;
        if (activatedAt == null) activatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(MedHistoryMasterOptionEntity oldEntity) {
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
        return medHistoryMasterOptionId != null ? medHistoryMasterOptionId.toString() : null;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return MedHistoryMasterOptionConst.TBL_MED_HISTORY_MASTER_OPTION;
    }

    @Override
    public MedHistoryMasterOptionEntity clone() {
        try {
            return (MedHistoryMasterOptionEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
