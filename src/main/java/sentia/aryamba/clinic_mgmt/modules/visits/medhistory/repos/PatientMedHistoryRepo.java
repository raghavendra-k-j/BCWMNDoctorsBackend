package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;

import java.util.List;

/**
 * Repository for patient_med_history table.
 * <p>
 * Code Review: COMPLETED
 */
@Repository
public interface PatientMedHistoryRepo extends JpaRepository<PatientMedHistoryEntity, Long> {

    /**
     * Retrieve all patient medical history records for a given patient ID, visit category, and pregnancy episode ID.
     * Code Review: COMPLETED
     */
    List<PatientMedHistoryEntity> findAllByPatientIdAndVisitCategoryAndPregnancyEpisodeId(
            String patientId,
            VisitCategory visitCategory,
            Long pregnancyEpisodeId
    );


    /**
     * Retrieve all patient medical history records for a given patient ID and visit category
     * Code Review: COMPLETED
     */
    List<PatientMedHistoryEntity> findAllByPatientIdAndVisitCategory(String patientId, VisitCategory visitCategory);


    /**
     * Retrieve all patient medical history records for a given patient ID, visit category, and visit ID.
     * Code Review: COMPLETED
     */
    List<PatientMedHistoryEntity> findAllByPatientIdAndVisitCategoryAndVisitId(String patientId, VisitCategory visitCategory, Long visitId);

}