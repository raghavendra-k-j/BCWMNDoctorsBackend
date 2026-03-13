package sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.AuditableEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientStatusConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.VisitHistoryConstants;

import java.time.LocalDateTime;
import java.util.List;


@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = PatientStatusConstants.TABLE_NAME)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PatientStatusEntity extends AuditableEntity
        implements AuditTrackable<PatientStatusEntity>, Cloneable{


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PatientStatusConstants.COL_PATIENT_STATUS_ID)
    private Integer patientStatusId;

    @Column(name = PatientStatusConstants.COL_PATIENT_ID)
    private String patientId;

    @Column(name = PatientStatusConstants.COL_PTST_STATUS)
    private String status;

    @Column(name = PatientStatusConstants.COL_PREGNANCY_NUMBER)
    private Integer pregnancyNumber;

    @Column(name = PatientStatusConstants.COL_HAS_RISK)
    private Boolean hasRiks;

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
    public List<AuditValue> getAuditData(PatientStatusEntity oldEntity) {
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
        return this.patientStatusId != null ? this.patientStatusId.toString() : null;
    }

    @Override
    public String getTableName() {
        return PatientStatusConstants.TABLE_NAME;
    }

    @Override
    public PatientStatusEntity clone() {
        try {
            return (PatientStatusEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
