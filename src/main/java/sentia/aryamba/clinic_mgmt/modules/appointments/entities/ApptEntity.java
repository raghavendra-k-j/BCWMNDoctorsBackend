package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserTypeConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Code Review: COMPLETED
 * Table Review: COMPLETED
 * //TODO: Add Inexes and Relationships
 */
@Entity
@Table(name = ApptConst.TBL_APPOINTMENT)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptEntity implements AuditTrackable<ApptEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptConst.COL_APPT_ID)
    private Long apptId;

    @Column(name = ApptConst.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = ApptConst.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = ApptConst.COL_PATIENT_ID)
    private Long patientId;

    @Column(name = ApptConst.COL_DOCTOR_ID)
    private Long doctorId;

    @Column(name = ApptConst.COL_SLOT_ID)
    private Long slotId;

    @Column(name = ApptConst.COL_APPT_PAYMENT_ID)
    private Long apptPaymentId;

    @Column(name = ApptConst.COL_APPT_CODE)
    private String apptCode;

    @Column(name = ApptConst.COL_APPT_DATE)
    private LocalDate apptDate;

    @Column(name = ApptConst.COL_APTS_STARTS_AT)
    private LocalDateTime startsAt;

    @Column(name = ApptConst.COL_APTS_ENDS_AT)
    private LocalDateTime endsAt;

    @Column(name = ApptConst.COL_STATUS)
    @Convert(converter = ApptStatusConverter.class)
    private ApptStatus status;

    @Column(name = ApptConst.COL_MEETING_ID)
    private Long meetingId;

    @Column(name = ApptConst.COL_TOTAL_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal totalAmount;

    @Column(name = ApptConst.COL_IS_FREE_APPOINTMENT)
    private Boolean isFreeAppointment;

    @Column(name = ApptConst.COL_CONSULTATION_MODE)
    @Convert(converter = ConsultationModeConverter.class)
    private ConsultationMode consultationMode;

    @Column(name = ApptConst.COL_CLINICAL_CATEGORY_ID)
    private Long clinicalCategoryId;

    @Column(name = ApptConst.COL_APPT_TYPE_ID)
    private Long apptTypeId;

    @Column(name = ApptConst.COL_REASON)
    private String reason;

    @Column(name = ApptConst.COL_SYMPTOMS)
    private String symptoms;

    @Column(name = ApptConst.COL_NOTES)
    private String notes;

    @Column(name = ApptConst.COL_HAS_RECORDS_TO_UPLOAD)
    private Boolean hasRecordsToUpload;

    @Column(name = ApptConst.COL_HOLD_EXPIRES_AT)
    private LocalDateTime holdExpiresAt;

    @Column(name = ApptConst.COL_CONFIRMED_AT)
    private LocalDateTime confirmedAt;

    @Column(name = ApptConst.COL_COMPLETED_AT)
    private LocalDateTime completedAt;

    @Column(name = ApptConst.COL_COMPLETED_BY_ID)
    private Long completedById;

    @Column(name = ApptConst.COL_CANCELLED_AT)
    private LocalDateTime cancelledAt;

    @Column(name = ApptConst.COL_CANCELLATION_REASON)
    private String cancellationReason;

    @Column(name = ApptConst.COL_CANCELLED_BY_ID)
    private Long cancelledById;

    @Column(name = ApptConst.COL_CANCELLED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType cancelledByUserType;

    @Column(name = ApptConst.COL_CANCELLATION_REASON_CODE)
    @Convert(converter = ApptCancelReasonCodeConverter.class)
    private ApptCancelReasonCode cancellationReasonCode;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType createdByUserType;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_BY_USER_TYPE)
    @Convert(converter = UserTypeConverter.class)
    private UserType updatedByUserType;

    @Version
    @Column(name = EntityConst.COL_VERSION)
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
    public List<AuditValue> getAuditData(ApptEntity oldEntity) {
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
        return apptId.toString();
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return ApptConst.TBL_APPOINTMENT;
    }

    @Override
    public ApptEntity clone() {
        try {
            return (ApptEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
