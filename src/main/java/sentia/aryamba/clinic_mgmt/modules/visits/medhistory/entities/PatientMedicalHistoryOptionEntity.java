package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.PatientMedicalHistoryOptionConst;

/**
 * Entity representing patient medical history option data.
 * This is a join table linking patient_med_history with med_history_master_option.
 * <p>
 * Code Review: COMPLETED
 */
@Entity
@Table(name = PatientMedicalHistoryOptionConst.TBL_PATIENT_MED_HISTORY_OPTION)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientMedicalHistoryOptionEntity {

    @Id
    @Column(name = PatientMedicalHistoryOptionConst.COL_PATIENT_MED_HISTORY_OPTION_ID)
    private Long patientMedHistoryOptionId;

    @Column(name = PatientMedicalHistoryOptionConst.COL_MED_HISTORY_MASTER_OPTION_ID, nullable = false)
    private Long medHistoryMasterOptionId;

    @Column(name = PatientMedicalHistoryOptionConst.COL_PATIENT_MED_HISTORY_ID, nullable = false)
    private Long patientMedHistoryId;
}
