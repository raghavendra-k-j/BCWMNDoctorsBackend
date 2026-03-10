package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptPaymentConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: COMPLETED
 * Table Review: COMPLETED
 * //TODO: Add Inexes and Relationships
 */
@Entity
@Table(name = ApptPaymentConst.TBL_APPT_PAYMENT)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptPaymentEntity implements AuditTrackable<ApptPaymentEntity>, Cloneable {

    @Id
    @Column(name = ApptPaymentConst.COL_APPT_PAYMENT_ID)
    private Long apptPaymentId;

    @Column(name = ApptPaymentConst.COL_APPT_ID)
    private Long apptId;

    @Column(name = ApptPaymentConst.COL_STATUS)
    @Convert(converter = ApptPaymentStatusConverter.class)
    private ApptPaymentStatus status;

    /**
     * Total amount charged for the appointment
     */
    @Column(name = ApptPaymentConst.COL_TOTAL_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal totalAmount;

    /**
     * Payment gateway fee charged for the appointment payment
     * Only available if payment was received or null
     */
    @Column(name = ApptPaymentConst.COL_PG_FEE, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal pgFee;

    /**
     * Net amount received after deducting payment gateway fees
     * Only available if payment was received or null
     */
    @Column(name = ApptPaymentConst.COL_NET_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal netAmount;


    /**
     * Amount refunded to the patient after cancellation.
     * Null if no refund has been processed.
     */
    @Column(name = ApptPaymentConst.COL_REFUNDED_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal refundedAmount;

    /**
     * Weather payment has been received for this appointment
     */
    @Column(name = ApptPaymentConst.COL_IS_PAYMENT_RECEIVED)
    private Boolean isPaymentReceived;

    /**
     * Weather payment has been approved for this appointment
     */
    @Column(name = ApptPaymentConst.COL_IS_PAYMENT_APPROVED)
    private Boolean isPaymentApproved;

    /**
     * Weather payment was received after appointment was cancelled
     */
    @Column(name = ApptPaymentConst.COL_IS_PAYMENT_RECEIVED_POST_CANCEL)
    private Boolean isPaymentReceivedPostCancel;

    /**
     * Payment gateway order id associated with this payment
     */
    @Column(name = ApptPaymentConst.COL_PG_ORDER_ID)
    private String pgOrderId;

    /**
     * Payment gateway payment id associated with successful payment
     */
    @Column(name = ApptPaymentConst.COL_PG_PAYMENT_ID)
    private String pgPaymentId;

    /**
     * When was the payment received status last synced with payment gateway
     */
    @Column(name = ApptPaymentConst.COL_LAST_PG_SYNCED_AT)
    private LocalDateTime lastPgSyncedAt;

    /**
     * Timestamp when the payment was actually made (from payment gateway).
     */
    @Column(name = ApptPaymentConst.COL_PAID_AT)
    private LocalDateTime paidAt;

    /**
     * In case of any discrepancies or issues with the payment, this flag indicates
     * whether human review is needed to resolveApptStatus the issue.
     */
    @Column(name = ApptPaymentConst.COL_NEEDS_HUMAN_REVIEW)
    private Boolean needsHumanReview;

    /**
     * Reason for requiring human review.
     */
    @Column(name = ApptPaymentConst.COL_HUMAN_REVIEW_REASON)
    @Convert(converter = HumanReviewReasonConverter.class)
    private HumanReviewReason humanReviewReason;


    //#region Audit and Versioning Fields
    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_CREATED_BY)
    private String createdBy;

    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType updatedByUserType;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private String updatedBy;

    @Version
    @Column(name = EntityConst.COL_VERSION, nullable = false)
    private Long version;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(ApptPaymentEntity oldEntity) {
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
        return apptPaymentId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ApptPaymentConst.TBL_APPT_PAYMENT;
    }

    @Override
    public ApptPaymentEntity clone() {
        try {
            return (ApptPaymentEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
    //#endregion

    public String getReceiptId() {
        return this.apptPaymentId.toString();
    }

}
