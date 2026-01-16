package sentia.aryamba.clinic_mgmt.modules.doctormgnt.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.constants.DoctorConsultationFeeConst;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = DoctorConsultationFeeConst.TBL_DOCTOR_CONSULTATION_FEE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class DoctorConsultationFeeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DoctorConsultationFeeConst.COL_DOCTOR_CONSULTATION_FEE_ID)
    private Long doctorConsultationFeeId;

    @Column(name = DoctorConsultationFeeConst.COL_DOCTOR_ID)
    private Long doctorId;

    @Column(name = DoctorConsultationFeeConst.COL_APPT_TYPE_ID)
    private Long apptTypeId;

    @Column(name = DoctorConsultationFeeConst.COL_FEE_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal feeAmount;

    @Column(name = DoctorConsultationFeeConst.COL_MIN_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal minAmount;

    @Column(name = DoctorConsultationFeeConst.COL_MAX_AMOUNT, precision = EntityConst.AMOUNT_MAX_PRECISION, scale = EntityConst.AMOUNT_MAX_SCALE)
    private BigDecimal maxAmount;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON, length = EntityConst.INACTIVE_REASON_MAX_LEN)
    private String inactivatedReason;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) isActive = Boolean.TRUE;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
