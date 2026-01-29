package sentia.aryamba.clinic_mgmt.modules.facility_branch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.BranchEntity;

/**
 * Code Review: COMPLETED
 */
@Repository
public interface BranchRepo extends JpaRepository<BranchEntity, Long> {

    /**
     * Check if a branch with the given name exists for the specified facility, ignoring case.
     * Code Review: COMPLETED
     */
    boolean existsByFacilityIdAndNameIgnoreCase(Long facilityId, String name);

    /**
     * Check if a branch with the given name exists for the specified facility.
     * Code Review: COMPLETED
     */
    boolean existsByFacilityIdAndNameIgnoreCaseAndBranchIdNot(Long facilityId, String name, Long branchId);
}
