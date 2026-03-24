package sentia.aryamba.clinic_mgmt.modules.patientvisit.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.VisitHistoryConstants;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = VisitHistoryConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitHistoryEntity extends AuditableEntity
        implements AuditTrackable<VisitHistoryEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = VisitHistoryConstants.COL_VISIT_ID)
    private Integer visitHistoryId;

    @Column(name = VisitHistoryConstants.COL_BRANCH_ID)
    private Long branchId;

    @Column(name = VisitHistoryConstants.COL_VHIS_CONSULTATION_MODE, length = 20)
    private String consultationMode;

    @Column(name = VisitHistoryConstants.COL_VHIS_VISIT_TYPE, length = 50)
    private String visitType;

    @Column(name = VisitHistoryConstants.COL_VHIS_VISIT_CATEGORY, length = 50)
    private String visitCategory;

    @Column(name = VisitHistoryConstants.COL_VHIS_VISIT_ID)
    private Integer visitId;

    @Column(name = VisitHistoryConstants.COL_VHIS_PARENT_VISIT_ID)
    private Integer parentVisitId;

    @Column(name = VisitHistoryConstants.COL_VHIS_VISIT_DATE)
    private LocalDate visitDate;

    @Column(name = VisitHistoryConstants.COL_VHIS_VISIT_TIME)
    private LocalTime visitTime;


    @Column(name = VisitHistoryConstants.COL_APPOINTMENT_ID)
    private Integer appointmentId;

    @Column(name = VisitHistoryConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = VisitHistoryConstants.COL_PREGNANCY_ID)
    private Integer pregnancyId;

    @Column(name = VisitHistoryConstants.COL_DOCTOR_ID)
    private Long doctorId;

    @Column(name = VisitHistoryConstants.COL_VISIT_PATIENT_STATUS)
    private String visitPatientStatus;

    @Transient
    private String doctorName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", insertable = false, updatable = false)
    private StaffEntity doctor;


    @Lob
    @Column(name = VisitHistoryConstants.COL_VHIS_COMPLAINTS, columnDefinition = "TEXT")
    private String complaints;

    @Lob
    @Column(name = VisitHistoryConstants.COL_VHIS_SYMPTOMS, columnDefinition = "TEXT")
    private String symptoms;

    @Lob
    @Column(name = VisitHistoryConstants.COL_VHIS_DIAGNOSIS, columnDefinition = "TEXT")
    private String diagnosis;

    @Lob
    @Column(name = VisitHistoryConstants.COL_VHIS_RISKS, columnDefinition = "TEXT")
    private String risks;

    @Lob
    @Column(name = VisitHistoryConstants.COL_VHIS_PLAN_OF_MGMT, columnDefinition = "TEXT")
    private String planOfManagement;

    @Lob
    @Column(name = VisitHistoryConstants.COL_VHIS_DOCTOR_PRIVATE_NOTES, columnDefinition = "TEXT")
    private String doctorPrivateNotes;

    @Column(name = VisitHistoryConstants.COL_VHIS_FOLLOWUP_DATE)
    private LocalDate followupDate;

    @Column(name = VisitHistoryConstants.COL_VHEA_FOLLOWUP_MODE)
    private String followupMode;

    @Column(name = VisitHistoryConstants.COL_VHEA_FOLLOWUP_INSTRUCTION)
    private String followupInstruction;

    @Column(name = VisitHistoryConstants.COL_VHEA_FOLLOWUP_UNIT)
    private String followupUnit;

    @Column(name = VisitHistoryConstants.COL_VHEA_FOLLOWUP_VALUE)
    private Integer followupValue;

    @Column(name = VisitHistoryConstants.COL_VHIS_PAYMENT_AMOUNT)
    private Double paymentAmount;

    @Column(name = VisitHistoryConstants.COL_VHIS_PAYMENT_STATUS)
    private String paymentStatus;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT)
    private LocalDateTime updatedAt;

    // ---------- Hooks ----------
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }


    // ---------- Audit ----------
    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(VisitHistoryEntity oldEntity) {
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
        return this.visitHistoryId != null ? this.visitHistoryId.toString() : null;
    }

    @Override
    public String getTableName() {
        return VisitHistoryConstants.TABLE_NAME;
    }

    @Override
    public VisitHistoryEntity clone() {
        try {
            return (VisitHistoryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
