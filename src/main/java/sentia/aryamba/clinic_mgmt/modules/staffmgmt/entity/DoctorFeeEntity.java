package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorFeeConst;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = DoctorFeeConst.TBL_DOCTOR_FEE)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DoctorFeeEntity implements AuditTrackable<DoctorFeeEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DoctorFeeConst.COL_FEE_ID, nullable = false)
    private Long feeId;

    @Column(name = DoctorFeeConst.COL_DOCTOR_ID, nullable = false)
    private Long doctorId;

    @Column(name = DoctorFeeConst.COL_FEE_TYPE, nullable = false, length = DoctorFeeConst.FEE_TYPE_MAX_LEN)
    private String feeType;

    @Column(name = DoctorFeeConst.COL_AMOUNT, nullable = false, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal amount;

    @Column(name = DoctorFeeConst.COL_DISPLAY_ORDER)
    private Integer displayOrder;

    @Column(name = DoctorFeeConst.COL_IS_CUSTOM)
    private Boolean isCustom;

    @Column(name = DoctorFeeConst.COL_MIN_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal minAmount;

    @Column(name = DoctorFeeConst.COL_MAX_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal maxAmount;

    @Column(name = DoctorFeeConst.COL_IS_DEFAULT)
    private Boolean isDefault;

/*//    3Dec2025 Arpitha
    @Column(name = DoctorConsultationFeeConst.COL_APPOINTMENT_TYPE_MASTER_ID)
    private Long apptTypeMaster;*/

    @Column(name = DoctorFeeConst.COL_DCNF_EFFECTIVE_FROM)
    private LocalDate effectiveFrom;

    @Column(name = DoctorFeeConst.COL_DCNF_CURRENCY)
    private Boolean currency;

    @Column(name = DoctorFeeConst.COL_DCNF_EFFECTIVE_DATE)
    private LocalDate effectiveDate;

    @Column(name = DoctorFeeConst.COL_DCNF_REMARKS)
    private String remarks;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON, length = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (isDefault == null) isDefault = Boolean.FALSE;
        if (isCustom == null) isCustom = Boolean.FALSE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(DoctorFeeEntity oldEntity) {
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
        return feeId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return DoctorFeeConst.TBL_DOCTOR_FEE;
    }

    @Override
    public DoctorFeeEntity clone() {
        try {
            return (DoctorFeeEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
