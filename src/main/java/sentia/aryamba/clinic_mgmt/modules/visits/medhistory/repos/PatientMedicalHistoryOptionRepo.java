package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedicalHistoryOptionEntity;

/**
 * Repository for patient_med_history_option table.
 * <p>
 * Code Review: COMPLETED
 */
@Repository
public interface PatientMedicalHistoryOptionRepo extends JpaRepository<PatientMedicalHistoryOptionEntity, Long> {

}
