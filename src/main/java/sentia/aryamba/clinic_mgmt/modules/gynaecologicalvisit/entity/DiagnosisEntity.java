package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.DiagnosisConstants;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@Entity
@Table(name = DiagnosisConstants.TABLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisEntity extends AuditableEntity
        implements AuditTrackable<DiagnosisEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DiagnosisConstants.ID)
    private Long visitDiagnosisId;

    @Column(name = DiagnosisConstants.PATIENT_ID)
    private String patientId;

    @Column(name = DiagnosisConstants.VISIT_ID)
    private Integer visitId;

    @Column(name = DiagnosisConstants.VISIT_TYPE)
    private String visitType;

    @Column(name = DiagnosisConstants.DIAG_ID)
    private Integer diagCode;

    @Column(name = DiagnosisConstants.DIAG_NAME)
    private String diagnosisName;

    /*@Column(name = DiagnosisConstants.Identified_Date)
    private LocalDate identifiedDate;*/

    @Column(name = DiagnosisConstants.ICD_CODE)
    private String icdCode;

    @Column(name = DiagnosisConstants.INITIAL_STATUS)
    private String diagnosisInitialStatus;

    @Column(name = DiagnosisConstants.TREATMENT)
    private String diagnosisTreatment;

    @Column(name = DiagnosisConstants.FINAL_STATUS)
    private String diagnosisFinalStatus;

    @Column(name = DiagnosisConstants.FINAL_VISIT_ID)
    private Integer diagnosisFinalVisitId;

    @Column(name = DiagnosisConstants.RESOLVED_DATE)
    private LocalDate diagnosisResolvedDate;

    @Column(name = DiagnosisConstants.NOTES)
    private String notes;

    @Column(name = EntityConst.COL_IS_ACTIVE)
    private Boolean isActive;

    @Column(name = EntityConst.COL_INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = EntityConst.COL_INACTIVATED_REASON)
    private String inactivatedReason;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ---------- Hooks ----------
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (isActive == null) isActive = Boolean.TRUE;

    }

    // ---------- Audit ----------
    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(DiagnosisEntity oldEntity) {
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
        return this.visitDiagnosisId != null ? this.visitDiagnosisId.toString() : null;
    }

    @Override
    public String getTableName() {
        return DiagnosisConstants.TABLE;
    }

    @Override
    public DiagnosisEntity clone() {
        try {
            return (DiagnosisEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}