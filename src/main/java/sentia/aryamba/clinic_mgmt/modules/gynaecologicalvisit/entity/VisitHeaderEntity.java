package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.VisitHeaderConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.VisitHistoryConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;


@Entity
@Table(name = VisitHeaderConstants.TABLE)
@Getter
@Setter
public class VisitHeaderEntity extends AuditableEntity
        implements AuditTrackable<VisitHeaderEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = VisitHeaderConstants.COL_VISIT_HEADER_ID)
    private Long visitHeaderId;

    @Column(name = VisitHeaderConstants.COL_FACILITY_ID)
    private Long facilityId;

    @Column(name = VisitHeaderConstants.COL_BRANCH_ID)
    private Long branchId;


    @Column(name = VisitHeaderConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = VisitHeaderConstants.COL_CONSULTATION_MODE)
    private String consultationMode;

    @Column(name = VisitHeaderConstants.COL_SEEN_BY)
    private Long seenBy;

    @Column(name = VisitHeaderConstants.COL_VISIT_ID)
    private Integer visitId;

    @Column(name = VisitHeaderConstants.COL_VISIT_PARENT_VISIT_ID)
    private Integer parentVisitId;

    @Column(name = VisitHeaderConstants.COL_APPOINTMENT_ID)
    private Long appointmentId;

    @Column(name = VisitHeaderConstants.COL_VISIT_TYPE)
    private String visitType;

    @Column(name = VisitHeaderConstants.COL_VISIT_CATEGORY)
    private String visitCategory;

    @Column(name = VisitHeaderConstants.COL_VISIT_DATE)
    private LocalDate visitDate;

    @Column(name = VisitHeaderConstants.COL_VISIT_TIME)
    private LocalTime visitTime;

    @Column(name = VisitHeaderConstants.COL_FOLLOWUP_DATE)
    private LocalDate followUpDate;

    @Column(name = VisitHeaderConstants.COL_DOCTOR_PRIVATE_NOTES)
    private String doctorPrivateNotes;

    @Column(name = VisitHeaderConstants.COL_FOLLOWUP_MODE)
    private String followUpMode;

    @Column(name = VisitHeaderConstants.COL_FOLLOWUP_INSTRUCTION)
    private String followUpInstruction;

    @Column(name = VisitHeaderConstants.COL_FOLLOWUP_UNIT)
    private String followUpUnit;

    @Column(name = VisitHeaderConstants.COL_FOLLOWUP_VALUE)
    private Integer followUpValue;

    @Column(name = VisitHeaderConstants.COL_ADVICE)
    private String advice;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY)
    private Long createdBy;

    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE)
    private LocalDateTime createdAt;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_BY)
    private Long updatedBy;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_DATE)
    private LocalDateTime updatedAt;


    @Transient
    private String doctorName;

    @Transient
    private String branchName;

    @Transient
    private String doctorSignature;


    // ---------- Hooks ----------
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    // ---------- Audit ----------
    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(VisitHeaderEntity oldEntity) {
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
        return this.visitHeaderId != null ? this.visitHeaderId.toString() : null;
    }

    @Override
    public String getTableName() {
        return VisitHistoryConstants.TABLE_NAME;
    }

    @Override
    public VisitHeaderEntity clone() {
        try {
            return (VisitHeaderEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
