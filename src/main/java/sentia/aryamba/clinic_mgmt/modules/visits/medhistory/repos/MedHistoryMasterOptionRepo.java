package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;


/**
 * Code Review: COMPLETED
 */
@Repository
public interface MedHistoryMasterOptionRepo extends JpaRepository<MedHistoryMasterOptionEntity, Long> {
    
}