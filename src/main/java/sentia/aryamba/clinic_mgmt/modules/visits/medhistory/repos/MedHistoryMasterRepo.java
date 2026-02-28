package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterEntity;

import java.util.List;
import java.util.Optional;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface MedHistoryMasterRepo extends JpaRepository<MedHistoryMasterEntity, Long>, QueryMedHistoryMasterRepo {

    /**
     * Find the first active medical history master record with given category, name and facilityId.
     *
     * @param category   the category to check
     * @param name       the name to check
     * @param facilityId the facility ID
     * @return optional containing the entity if found
     * Code Review: COMPLETED
     */
    Optional<MedHistoryMasterEntity> findFirstByCategoryAndNameAndFacilityIdAndIsActiveTrue(
            MedHistoryCategory category, String name, Long facilityId);

    /**
     * Find the first active medical history master record with given category, name and facilityId,
     * excluding the record with the specified ID (for updates).
     *
     * @param category           the category to check
     * @param name               the name to check
     * @param facilityId         the facility ID
     * @param medHistoryMasterId the master ID to exclude
     * @return optional containing the entity if found
     * Code Review: COMPLETED
     */
    Optional<MedHistoryMasterEntity> findFirstByCategoryAndNameAndFacilityIdAndIsActiveTrueAndMedHistoryMasterIdNot(
            MedHistoryCategory category, String name, Long facilityId, Long medHistoryMasterId);

    /**
     * Find all medical history master records for a given facility ID and a set of master IDs.
     *
     * @param facilityId the facility ID
     * @param ids        the master IDs to include
     * @return list of medical history master entities
     * Code Review: COMPLETED
     */
    List<MedHistoryMasterEntity> findAllByFacilityIdAndMedHistoryMasterIdIn(Long facilityId, Iterable<Long> ids);

    /**
     * Find all medical history master records for a given facility ID, IDs and category.
     *
     * @param facilityId the facility ID
     * @param masterIds  the master IDs to include
     * @param category   the medical history category
     * @return list of medical history master entities
     * Code Review: COMPLETED
     */
    List<MedHistoryMasterEntity> findAllByFacilityIdAndMedHistoryMasterIdInAndCategory(Long facilityId,
                                                                                       List<Long> masterIds, MedHistoryCategory category);


    /**
     * Find a medical history master record by facility ID and master ID.
     * Code Review: COMPLETED
     */
    Optional<MedHistoryMasterEntity> findByFacilityIdAndMedHistoryMasterId(Long facilityId, Long medHistoryMasterId);

    /**
     * Find the maximum display order for medical history master records
     * within a given facility and category.
     *
     * @param facilityId the facility ID
     * @param category   the medical history category
     * @return optional containing the maximum display order if found
     * Code Review: COMPLETED
     */
    @Query("SELECT MAX(m.displayOrder) FROM MedHistoryMasterEntity m WHERE m.facilityId = :facilityId AND m.category = :category")
    Optional<Integer> findMaxDisplayOrderByFacilityIdAndCategory(Long facilityId, MedHistoryCategory category);


    /**
     * Find all medical history master records for a given facility ID and category.
     * Code Review: COMPLETED
     */
    List<MedHistoryMasterEntity> findAllByFacilityIdAndCategory(Long facilityId, MedHistoryCategory category);
}
