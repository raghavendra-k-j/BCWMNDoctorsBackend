package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCancellationConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Tracks detailed cancellation triggers and refund calculations for appointments.
 * Code Review: COMPLETED
 */
@Entity
@Table(name = ApptCancellationConst.TBL_APPT_CANCELLATION)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptCancellationEntity implements AuditTrackable<ApptCancellationEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptCancellationConst.COL_APPT_CANCELLATION_ID)
    private Long apptCancellationId;

    @Column(name = ApptCancellationConst.COL_APPT_ID)
    private Long apptId;

    @Column(name = ApptCancellationConst.COL_APPT_CANCELLATION_REASON_CODE)
    private String apptCancellationReasonCode;

    @Column(name = ApptCancellationConst.COL_CANCELLATION_REASON)
    private String cancellationReason;

    @Column(name = ApptCancellationConst.COL_CANCELLED_AT)
    private LocalDateTime cancelledAt;

    @Column(name = ApptCancellationConst.COL_IS_SYSTEM_INITIATED)
    private Boolean isSystemInitiated;

    @Column(name = ApptCancellationConst.COL_CANCELLED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType cancelledByUserType;

    @Column(name = ApptCancellationConst.COL_CANCELLED_BY)
    private String cancelledBy;

    @Column(name = ApptCancellationConst.COL_REFUND_TIER)
    @Convert(converter = RefundTierConverter.class)
    private RefundTier refundTier;

    @Column(name = ApptCancellationConst.COL_REFUND_PERCENTAGE)
    private Integer refundPercentage;

    @Column(name = ApptCancellationConst.COL_CALCULATED_REFUND_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal calculatedRefundAmount;

    @Column(name = ApptCancellationConst.COL_REFUND_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal refundAmount;

    @Column(name = ApptCancellationConst.COL_REFUND_STATUS)
    @Convert(converter = CancellationRefundStatusConverter.class)
    private CancellationRefundStatus refundStatus;

    @Column(name = ApptCancellationConst.COL_REFUND_INELIGIBLE_REASON)
    @Convert(converter = RefundIneligibleReasonConverter.class)
    private RefundIneligibleReason ineligibleReason;

    @Column(name = ApptCancellationConst.COL_REFUND_MODE)
    @Convert(converter = RefundModeConverter.class)
    private RefundMode refundMode;

    @Column(name = ApptCancellationConst.COL_APPT_PG_REFUND_ID)
    private Long apptPgRefundId;

    /**
     * Whether the payment gateway (PG) fee was absorbed by the clinic during this cancellation.
     * Only set when the cancellation reason uses the {@code FIXED_PERCENTAGE} refund policy.
     * <ul>
     *   <li>{@code null}  – not applicable (TIME_BASED or CUSTOM_FIXED_AMOUNT policy)</li>
     *   <li>{@code true}  – clinic absorbed the fee; refund was calculated on {@code totalAmount}</li>
     *   <li>{@code false} – user absorbed the fee; refund was calculated on {@code netAmount}</li>
     * </ul>
     */
    @Column(name = ApptCancellationConst.COL_PG_FEE_ABSORBED)
    private Boolean pgFeeAbsorbed;

    @Column(name = ApptCancellationConst.COL_REFUNDED_AT)
    private LocalDateTime refundedAt;

    //#region Audit and Versioning Fields
    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private String createdBy;

    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private String updatedBy;

    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType updatedByUserType;

    @Version
    @Column(name = EntityConst.COL_VERSION)
    private Long version;
    //#endregion

    //#region Audit Methods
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
    @JsonIgnore
    public List<AuditValue> getAuditData(ApptCancellationEntity oldEntity) {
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
        return apptCancellationId != null ? apptCancellationId.toString() : null;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ApptCancellationConst.TBL_APPT_CANCELLATION;
    }

    @Override
    public ApptCancellationEntity clone() {
        try {
            return (ApptCancellationEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
    //#endregion
}
