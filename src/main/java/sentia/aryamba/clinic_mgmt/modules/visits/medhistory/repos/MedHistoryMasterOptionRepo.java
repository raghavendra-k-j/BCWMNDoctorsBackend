package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;

import java.util.List;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface MedHistoryMasterOptionRepo extends JpaRepository<MedHistoryMasterOptionEntity, Long> {

    /**
     * Find all options for a given medical history master.
     *
     * @param medHistoryMasterId the master ID
     * @return list of options
     */
    List<MedHistoryMasterOptionEntity> findAllByMedHistoryMasterId(Long medHistoryMasterId);


    /**
     * Find all options for a list of medical history master IDs.
     *
     * @param medHistoryMasterIds the list of master IDs
     * @return list of options
     */
    List<MedHistoryMasterOptionEntity> findAllByMedHistoryMasterIdIn(List<Long> medHistoryMasterIds);

    /**
     * Find all active options for a given medical history master.
     *
     * @param medHistoryMasterId the master ID
     * @return list of active options
     */
    List<MedHistoryMasterOptionEntity> findAllByMedHistoryMasterIdAndIsActiveTrue(Long medHistoryMasterId);


}