package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;

import java.util.List;

/**
 * Repository for patient_med_history_option table.
 * <p>
 * Code Review: COMPLETED
 */
@Repository
public interface PatientMedHistoryOptionRepo extends JpaRepository<PatientMedHistoryOptionEntity, Long> {

    /**
     * Count patient records that reference a given master option.
     *
     * @param medHistoryMasterOptionId the option ID
     * @return count of patient records
     * Code Review: COMPLETED
     */
    long countByMedHistoryMasterOptionId(Long medHistoryMasterOptionId);

    /**
     * Find all patient medical history option records for a list of patient medical history IDs.
     * Code Review: COMPLETED
     */
    List<PatientMedHistoryOptionEntity> findAllByPatientMedHistoryIdIn(List<Long> patientMedHistoryIds);
}
