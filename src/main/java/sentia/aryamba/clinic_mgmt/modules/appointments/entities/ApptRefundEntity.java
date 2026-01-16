package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptRefundConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = ApptRefundConst.TBL_APPT_REFUND)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApptRefundEntity implements AuditTrackable<ApptRefundEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptRefundConst.COL_APP_REFUND_ID)
    private Long refundId;

    @Column(name = ApptRefundConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = ApptRefundConst.COL_APPT_ID)
    private Long apptId;

    @Column(name = ApptRefundConst.COL_APPT_PAYMENT_ID)
    private Long apptPaymentId;

    @Column(name = ApptRefundConst.COL_PG_REFUND_ID)
    private String pgRefundId;

    @Column(name = ApptRefundConst.COL_STATUS)
    @Convert(converter = ApptRefundStatusConverter.class)
    private ApptRefundStatus status;

    //#region Payment Information
    /**
     * EARLY or LATE based on cancellation timing.
     */
    @Column(name = ApptRefundConst.COL_REFUND_TIER)
    @Convert(converter = RefundTierConverter.class)
    private RefundTier refundTier;

    /**
     * Refund percentage applied (0-100).
     */
    @Column(name = ApptRefundConst.COL_REFUND_PERCENTAGE)
    private Integer refundPercentage;

    /**
     * System-calculated refund amount.
     */
    @Column(name = ApptRefundConst.COL_CALCULATED_REFUND_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal calculatedRefundAmount;

    /**
     * Final refund amount (maybe edited by staff).
     */
    @Column(name = ApptRefundConst.COL_FINAL_REFUND_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal finalRefundAmount;

    /**
     * Reason for staff editing the amount.
     */
    @Column(name = ApptRefundConst.COL_AMOUNT_EDITED_REASON)
    private String amountEditedReason;

    //#endregion

    //#region Audit and Versioning Fields

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Enumerated(EnumType.STRING)
    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    private UserType updatedByUserType;

    @Version
    @Column(name = EntityConst.COL_VERSION)
    private Integer version;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (status == null) status = ApptRefundStatus.PENDING;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(ApptRefundEntity oldEntity) {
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
        return refundId != null ? refundId.toString() : null;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ApptRefundConst.TBL_APPT_REFUND;
    }

    @Override
    public ApptRefundEntity clone() {
        try {
            return (ApptRefundEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }

    //#endregion
}