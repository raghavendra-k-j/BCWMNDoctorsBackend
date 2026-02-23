package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterEntity;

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
     */
    Optional<MedHistoryMasterEntity> findFirstByCategoryAndNameAndFacilityIdAndIsActiveTrueAndMedHistoryMasterIdNot(
            MedHistoryCategory category, String name, Long facilityId, Long medHistoryMasterId);
}
