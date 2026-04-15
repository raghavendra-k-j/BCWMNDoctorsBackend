package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCancellationReasonConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRefundPolicy;

import java.time.LocalDateTime;

@Entity
@Table(name = ApptCancellationReasonConst.TBL_APPT_CANCELLATION_REASON_MASTER)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptCancellationReasonMasterEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = ApptCancellationReasonConst.COL_APPT_CANCELLATION_REASON_MASTER_ID)
    private Long apptCancellationReasonMasterId;

    @Column(name = ApptCancellationReasonConst.COL_FACILITY_ID, nullable = false)
    private Long facilityId;

    @Column(name = ApptCancellationReasonConst.COL_APPT_CANCELLATION_REASON_CODE, nullable = false, length = ApptCancellationReasonConst.REASON_CODE_MAX_LENGTH)
    private String apptCancellationReasonCode;

    @Column(name = ApptCancellationReasonConst.COL_LABEL, nullable = false, length = ApptCancellationReasonConst.LABEL_MAX_LENGTH)
    private String label;

    @Column(name = ApptCancellationReasonConst.COL_SHOW_TO_STAFF, nullable = false)
    private Boolean showToStaff;

    @Column(name = ApptCancellationReasonConst.COL_SHOW_TO_PATIENT, nullable = false)
    private Boolean showToPatient;

    @Column(name = ApptCancellationReasonConst.COL_SHOW_IN_AVAILABILITY_MODIFICATION, nullable = false)
    private Boolean showInAvailabilityModification;

    @Column(name = ApptCancellationReasonConst.COL_AVAILABILITY_MODIFICATION_DISPLAY_ORDER)
    private Integer availabilityModificationDisplayOrder;

    @Column(name = ApptCancellationReasonConst.COL_STAFF_DISPLAY_ORDER)
    private Integer staffDisplayOrder;

    @Column(name = ApptCancellationReasonConst.COL_PATIENT_DISPLAY_ORDER)
    private Integer patientDisplayOrder;

    @Column(name = ApptCancellationReasonConst.COL_REFUND_POLICY, nullable = false)
    @Convert(converter = ApptRefundPolicyJsonConverter.class)
    private ApptRefundPolicy refundPolicy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_IS_ACTIVE, nullable = false)
    private Boolean isActive;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (isActive == null) isActive = true;
        if (refundPolicy == null) refundPolicy = new ApptRefundPolicy();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        if (refundPolicy == null) refundPolicy = new ApptRefundPolicy();
    }
}
