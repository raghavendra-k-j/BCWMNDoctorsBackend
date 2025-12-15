package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptRefundConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing an appointment refund request.
 * 
 * <p>Refunds are processed asynchronously:
 * <ol>
 *   <li>When appointment is cancelled, a PENDING refund record is created</li>
 *   <li>Background scheduler picks up PENDING refunds and calls PG API</li>
 *   <li>Status is updated based on PG response (SUCCESS/FAILED)</li>
 *   <li>Failed refunds are retried with exponential backoff</li>
 * </ol>
 */
@Entity
@Table(name = ApptRefundConst.TBL_APPT_REFUND)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApptRefundEntity implements AuditTrackable<ApptRefundEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptRefundConst.COL_REFUND_ID)
    private Long refundId;

    @Column(name = ApptRefundConst.COL_REFUND_UID, nullable = false, length = ApptRefundConst.REFUND_UID_MAX_LEN)
    private String refundUid;

    // Foreign Keys
    @Column(name = ApptRefundConst.COL_APPOINTMENT_ID, nullable = false)
    private Long appointmentId;

    @Column(name = ApptRefundConst.COL_APPT_PAYMENT_ID, nullable = false)
    private Long apptPaymentId;

    @Column(name = ApptRefundConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    // Refund Details
    @Column(name = ApptRefundConst.COL_REFUND_AMOUNT, nullable = false, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal refundAmount;

    @Column(name = ApptRefundConst.COL_REFUND_REASON, length = ApptRefundConst.REFUND_REASON_MAX_LEN)
    private String refundReason;

    // Status Tracking
    @Column(name = ApptRefundConst.COL_STATUS, nullable = false, length = ApptRefundConst.STATUS_MAX_LEN)
    @Convert(converter = ApptRefundStatusConverter.class)
    private ApptRefundStatus status;

    @Column(name = ApptRefundConst.COL_PG_REFUND_ID, length = ApptRefundConst.PG_REFUND_ID_MAX_LEN)
    private String pgRefundId;

    @Column(name = ApptRefundConst.COL_PG_STATUS, length = ApptRefundConst.PG_STATUS_MAX_LEN)
    private String pgStatus;

    @Column(name = ApptRefundConst.COL_PG_RESPONSE_JSON, columnDefinition = "TEXT")
    private String pgResponseJson;

    // Processing Metadata
    @Column(name = ApptRefundConst.COL_ATTEMPTS, nullable = false)
    private Integer attempts;

    @Column(name = ApptRefundConst.COL_NEXT_RETRY_AT)
    private LocalDateTime nextRetryAt;

    @Column(name = ApptRefundConst.COL_LAST_ATTEMPTED_AT)
    private LocalDateTime lastAttemptedAt;

    @Column(name = ApptRefundConst.COL_PROCESSED_AT)
    private LocalDateTime processedAt;

    @Column(name = ApptRefundConst.COL_FAILED_REASON, columnDefinition = "TEXT")
    private String failedReason;

    // Initiated By
    @Column(name = ApptRefundConst.COL_INITIATED_BY_STAFF_ID)
    private Long initiatedByStaffId;

    @Column(name = ApptRefundConst.COL_INITIATED_BY_PATIENT_ID)
    private Long initiatedByPatientId;

    // Audit
    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = EntityConst.COL_VERSION, nullable = false)
    private Integer version;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (status == null) status = ApptRefundStatus.PENDING;
        if (attempts == null) attempts = 0;
        if (version == null) version = 0;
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
}
