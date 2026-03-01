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
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.MedHistoryMasterConst;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: COMPLETED
 */
@Entity
@Table(name = MedHistoryMasterConst.TBL_MED_HISTORY_MASTER)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedHistoryMasterEntity implements AuditTrackable<MedHistoryMasterEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MedHistoryMasterConst.COL_MED_HISTORY_MASTER_ID)
    private Long medHistoryMasterId;

    @Column(name = MedHistoryMasterConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = MedHistoryMasterConst.COL_CATEGORY, nullable = false)
    @Convert(converter = MedHistoryCategoryConverter.class)
    private MedHistoryCategory category;

    @Column(name = MedHistoryMasterConst.COL_NAME, nullable = false, length = MedHistoryMasterConst.NAME_MAX_LEN)
    private String name;

    @Column(name = MedHistoryMasterConst.COL_INPUT_TYPE, nullable = false)
    @Convert(converter = MedHistoryInputTypeConverter.class)
    private MedHistoryInputType inputType;

    @Column(name = MedHistoryMasterConst.COL_DISPLAY_DEFAULT, nullable = false)
    private Boolean displayDefault;

    @Column(name = MedHistoryMasterConst.COL_DISPLAY_ORDER, nullable = false)
    private Integer displayOrder;

    @Column(name = MedHistoryMasterConst.COL_NO_OPTION_LABEL, length = MedHistoryMasterConst.NO_OPTION_LABEL_MAX_LEN)
    private String noOptionLabel;

    @Column(name = MedHistoryMasterConst.COL_NO_OPTION_POSITION)
    @Convert(converter = NoOptionPositionConverter.class)
    private NoOptionPosition noOptionPosition;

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
        if (displayDefault == null) displayDefault = true;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(MedHistoryMasterEntity oldEntity) {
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
        return medHistoryMasterId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return MedHistoryMasterConst.TBL_MED_HISTORY_MASTER;
    }

    @Override
    public MedHistoryMasterEntity clone() {
        try {
            return (MedHistoryMasterEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
