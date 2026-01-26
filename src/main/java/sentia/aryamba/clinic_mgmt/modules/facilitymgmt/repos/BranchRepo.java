package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;

import java.util.Optional;

@Repository
public interface BranchRepo extends JpaRepository<BranchEntity, Long> {
    Optional<BranchEntity> findByFacilityIdAndBranchId(Long facilityId, Long branchId);

    BranchEntity findFirstByFacilityId(Long facilityId);

    /**
     * Check if a branch is active by facility ID and branch ID.
     * Code Review: COMPLETED
     */
    @Query("SELECT COUNT(b) > 0 FROM BranchEntity b WHERE b.facilityId = :facilityId AND b.branchId = :branchId AND b.isActive = true")
    boolean isBranchActive(Long facilityId, Long branchId);
}
