package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.PatientMedHistoryOptionConst;

import java.util.List;

/**
 * Entity representing patient medical history option data.
 * This is a join table linking patient_med_history with med_history_master_option.
 * <p>
 * Code Review: COMPLETED
 */
@Entity
@Table(name = PatientMedHistoryOptionConst.TBL_PATIENT_MED_HISTORY_OPTION)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedHistoryOptionEntity implements AuditTrackable<PatientMedHistoryOptionEntity>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = PatientMedHistoryOptionConst.COL_PATIENT_MED_HISTORY_OPTION_ID)
    private Long patientMedHistoryOptionId;

    @Column(name = PatientMedHistoryOptionConst.COL_MED_HISTORY_MASTER_OPTION_ID, nullable = false)
    private Long medHistoryMasterOptionId;

    @Column(name = PatientMedHistoryOptionConst.COL_PATIENT_MED_HISTORY_ID, nullable = false)
    private Long patientMedHistoryId;

    /**
     * Temporary field to hold the parent patientMedHistoryId during processing, not persisted in the database.
     * This is used to link options to their parent medical history record before the parent record's ID is generated and assigned.
     */
    @Transient
    private String tempParentId;


    @Override
    public List<AuditValue> getAuditData(PatientMedHistoryOptionEntity oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);
    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);
    }

    @Override
    public String getAuditRecordId() {
        return String.valueOf(patientMedHistoryOptionId);
    }

    @Override
    public String getTableName() {
        return PatientMedHistoryOptionConst.TBL_PATIENT_MED_HISTORY_OPTION;
    }

    @Override
    public PatientMedHistoryOptionEntity clone() {
        try {
            return (PatientMedHistoryOptionEntity) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}