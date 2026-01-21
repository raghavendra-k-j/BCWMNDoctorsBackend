package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.DiagnosisFollowUpConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.VisitHistoryConstants;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = DiagnosisFollowUpConstants.TABLE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisFollowupEntity  extends AuditableEntity
        implements AuditTrackable<DiagnosisFollowupEntity>, Cloneable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DiagnosisFollowUpConstants.COL_DIAGNOSIS_FOLLOWUP_ID)
    private Long diagnosisFollowupId;

    @Column(name = DiagnosisFollowUpConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = DiagnosisFollowUpConstants.COL_VISIT_DIAGNOSIS_ID)
    private Long visitDiagnosisId;

    @Column(name = DiagnosisFollowUpConstants.COL_VISIT_ID)
    private Integer visitId;

    @Column(name = DiagnosisFollowUpConstants.COL_INITIAL_ORIGIN)
    private Boolean initialOrigin;

    @Column(name = DiagnosisFollowUpConstants.COL_STATUS)
    private String diagnosisStatus;

    @Column(name = DiagnosisFollowUpConstants.COL_TREATMENT)
    private String treatment;

    @Column(name = DiagnosisFollowUpConstants.COL_NOTES)
    private String notes;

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
    }

    // ---------- Audit ----------
    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(DiagnosisFollowupEntity oldEntity) {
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
        return this.diagnosisFollowupId != null ? this.diagnosisFollowupId.toString() : null;
    }

    @Override
    public String getTableName() {
        return VisitHistoryConstants.TABLE_NAME;
    }

    @Override
    public DiagnosisFollowupEntity clone() {
        try {
            return (DiagnosisFollowupEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
