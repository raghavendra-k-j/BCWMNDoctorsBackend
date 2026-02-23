package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;

/**
 * Repository for patient_med_history table.
 * <p>
 * Code Review: COMPLETED
 */
@Repository
public interface PatientMedHistoryRepo extends JpaRepository<PatientMedHistoryEntity, Long> {

}
