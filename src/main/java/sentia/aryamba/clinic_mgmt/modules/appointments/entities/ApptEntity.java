package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = ApptConst.TBL_APPOINTMENT)
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ApptEntity implements AuditTrackable<ApptEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptConst.COL_APPT_ID, nullable = false)
    private Long apptId;

    @Column(name = ApptConst.COL_APPT_CODE, nullable = false, length = ApptConst.APPT_CODE_MAX_LEN)
    private String apptCode;

    @Column(name = ApptConst.COL_APPT_UID, nullable = false, length = ApptConst.APPT_UID_MAX_LEN)
    private String apptUid;

    @Column(name = ApptConst.COL_DOCTOR_ID, nullable = false)
    private Long doctorId;

    @Column(name = ApptConst.COL_PATIENT_ID, nullable = false)
    private Long patientId;

    @Column(name = ApptConst.COL_SLOT_ID, nullable = false)
    private Long slotId;

    @Column(name = ApptConst.COL_STATUS, nullable = false, length = ApptConst.STATUS_MAX_LEN)
    @Convert(converter = ApptStatusConverter.class)
    private ApptStatus status;

    @Column(name = ApptConst.COL_CONSULTATION_MODE)
    @Convert(converter = ConsultationModeConverter.class)
    private ConsultationMode consultationMode;

    @Column(name = ApptConst.COL_CLINICAL_CATEGORY_ID)
    private Long clinicalCategoryId;

    @Column(name = ApptConst.COL_TOTAL_AMOUNT, nullable = false, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal totalAmount;


    /*@Column(name = ApptConst.COL_APPT_PAYMENT_ID)
    private Long apptPaymentId;Arpitha*/

    @Column(name = ApptConst.COL_CONSULTATION_TYPE, nullable = false, length = ApptConst.CONSULTATION_TYPE_MAX_LENGTH)
    private Integer consultationType;

    @Column(name = ApptConst.COL_REASON, nullable = false, length = ApptConst.REASON_MAX_LENGTH)
    private String reason;

    @Column(name = ApptConst.COL_APTS_START)
    private LocalTime startTime;

    @Column(name = ApptConst.COL_APTS_DATE)
    private LocalDate aptDate;

    @Column(name = ApptConst.COL_APTS_PAYMENT_STATUS)
    private ApptPaymentStatus paymentStatus;

    @Column(name = ApptConst.COL_APTS_FEE_COLLECTED)
    private Long feeCollected;

    @Column(name = ApptConst.COL_SYMPTOMS, length = ApptConst.SYMPTOMS_MAX_LENGTH)
    private String symptoms;

    @Lob
    @Column(name = ApptConst.COL_NOTES)
    private String notes;

    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

   /* @Version
    @Column(name = EntityConst.COL_VERSION, nullable = false)
    private Integer version;*/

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
