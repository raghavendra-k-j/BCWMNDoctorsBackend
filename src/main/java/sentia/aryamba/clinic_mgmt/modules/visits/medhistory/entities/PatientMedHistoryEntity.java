package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.constants.PatientConst;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategoryConverter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.PatientMedHistoryConst;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Entity representing patient medical history data.
 * <p>
 * Code Review: COMPLETED
 */
@Entity
@Table(name = PatientMedHistoryConst.TBL_PATIENT_MED_HISTORY)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedHistoryEntity implements AuditTrackable<PatientMedHistoryEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PatientMedHistoryConst.COL_PATIENT_MED_HISTORY_ID)
    private Long patientMedHistoryId;

    @Column(name = PatientMedHistoryConst.COL_MED_HISTORY_MASTER_ID, nullable = false)
    private Long medHistoryMasterId;

    @Column(name = PatientMedHistoryConst.COL_PATIENT_ID, nullable = false, length = PatientConst.PATIENT_ID_MAX_LEN)
    private String patientId;

    @Column(name = PatientMedHistoryConst.COL_VISIT_CATEGORY, nullable = false)
    @Convert(converter = VisitCategoryConverter.class)
    private VisitCategory visitCategory;

    @Column(name = PatientMedHistoryConst.COL_VISIT_ID)
    private Long visitId;

    @Column(name = PatientMedHistoryConst.COL_PREGNANCY_EPISODE_ID)
    private Long pregnancyEpisodeId;

    @Column(name = PatientMedHistoryConst.COL_PMDH_TEXT_VALUE, length = PatientMedHistoryConst.TEXT_VALUE_MAX_LEN)
    private String textValue;

    @Column(name = PatientMedHistoryConst.COL_PMDH_SINCE, length = PatientMedHistoryConst.SINCE_MAX_LEN)
    private String since;

    @Column(name = PatientMedHistoryConst.COL_PMDH_NOTES, length = PatientMedHistoryConst.TEXT_VALUE_MAX_LEN)
    private String notes;

    @Column(name = PatientMedHistoryConst.COL_PMED_IS_RISK, nullable = false)
    private Boolean isRisk;

    @Column(name = PatientMedHistoryConst.COL_PMED_PLAN_OF_MANAGEMENT, length = PatientMedHistoryConst.TEXT_VALUE_MAX_LEN)
    private String planOfManagement;

    @Column(name = EntityConst.COL_CREATED_BY)
    private Long createdBy;

    @Column(name = EntityConst.COL_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = EntityConst.COL_UPDATED_BY)
    private Long updatedBy;

    @Column(name = EntityConst.COL_UPDATED_AT, nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Used for temporary identification before the entity is persisted and gets its generated ID.
     * Useful for batch processing
     */
    @Transient
    private String tempId;

    @Transient
    private String name;


    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (isRisk == null) isRisk = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Override
    @JsonIgnore
    public List<AuditValue> getAuditData(PatientMedHistoryEntity oldEntity) {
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
        return patientMedHistoryId != null ? patientMedHistoryId.toString() : null;
    }

    @Override
    @JsonIgnore
    public String getTableName() {
        return PatientMedHistoryConst.TBL_PATIENT_MED_HISTORY;
    }

    @Override
    public PatientMedHistoryEntity clone() {
        try {
            return (PatientMedHistoryEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}