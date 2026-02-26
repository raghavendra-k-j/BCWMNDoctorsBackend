package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;

import java.util.List;

/**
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
    List<PatientMedHistoryEntity> findAllByPatientIdAndVisitCategory(
            String patientId,
            VisitCategory visitCategory
    );


    /**
     * Retrieve all patient medical history records for a given patient ID, visit category, and visit ID.
     * Code Review: COMPLETED
     */
    List<PatientMedHistoryEntity> findAllByPatientIdAndVisitCategoryAndVisitId(
            String patientId,
            VisitCategory visitCategory,
            Long visitId
    );

    /**
     * Count patient medical history records for a given medical history master ID.
     * Used to determine if a medical history master can be safely deactivated.
     * Code Review: COMPLETED
     */
    long countByMedHistoryMasterId(Long medHistoryMasterId);

    /**
     * Retrieve all patient medical history records for a given patient ID, visit category,
     * pregnancy episode ID, and med history category using JOIN.
     * Code Review: COMPLETED
     */
    @Query("""
            SELECT p FROM PatientMedHistoryEntity p
            JOIN MedHistoryMasterEntity m ON p.medHistoryMasterId = m.medHistoryMasterId
            WHERE p.patientId = :patientId
            AND p.visitCategory = :visitCategory
            AND p.pregnancyEpisodeId = :pregnancyEpisodeId
            AND m.category = :category
            """)
    List<PatientMedHistoryEntity> findAllByPatientIdAndVisitCategoryAndPregnancyEpisodeIdAndMedHistoryCategory(
            @Param("patientId") String patientId,
            @Param("visitCategory") VisitCategory visitCategory,
            @Param("pregnancyEpisodeId") Long pregnancyEpisodeId,
            @Param("category") MedHistoryCategory category
    );

    /**
     * Retrieve all patient medical history records for a given patient ID, visit category,
     * and med history category using JOIN.
     * Code Review: COMPLETED
     */
    @Query("""
            SELECT p FROM PatientMedHistoryEntity p
            JOIN MedHistoryMasterEntity m ON p.medHistoryMasterId = m.medHistoryMasterId
            WHERE p.patientId = :patientId
            AND p.visitCategory = :visitCategory
            AND m.category = :category
            AND p.visitId IS NULL
            """)
    List<PatientMedHistoryEntity> findAllByPatientIdAndVisitCategoryAndMedHistoryCategoryAndVisitIdNull(
            @Param("patientId") String patientId,
            @Param("visitCategory") VisitCategory visitCategory,
            @Param("category") MedHistoryCategory category
    );

    /**
     * Retrieve all patient medical history records for a given patient ID, visit category,
     * visit ID, and med history category using JOIN.
     * Code Review: COMPLETED
     */
    @Query("""
            SELECT p FROM PatientMedHistoryEntity p
            JOIN MedHistoryMasterEntity m ON p.medHistoryMasterId = m.medHistoryMasterId
            WHERE p.patientId = :patientId
            AND p.visitCategory = :visitCategory
            AND p.visitId = :visitId
            AND m.category = :category
            """)
    List<PatientMedHistoryEntity> findAllByPatientIdAndVisitCategoryAndVisitIdAndMedHistoryCategory(
            @Param("patientId") String patientId,
            @Param("visitCategory") VisitCategory visitCategory,
            @Param("visitId") Long visitId,
            @Param("category") MedHistoryCategory category
    );
}