package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterEntity;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface MedHistoryMasterRepo extends JpaRepository<MedHistoryMasterEntity, Long> {
    
}