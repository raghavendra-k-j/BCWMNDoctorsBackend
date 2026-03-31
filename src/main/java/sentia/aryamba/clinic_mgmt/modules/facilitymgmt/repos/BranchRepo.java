package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;

import java.util.Optional;

@Repository
public interface BranchRepo extends JpaRepository<BranchEntity, Long>, JpaSpecificationExecutor<BranchEntity> {

    /**
     * TODO: This method is deprecated and should not be used.
     *
     * @deprecated This Looks like a bug, Please use proper branch fetching methods.
     * Retrieves the very first branch created for a facility, often used as a fallback default.
     * Code Review: COMPLETED
     */
    BranchEntity findFirstByFacilityId(Long facilityId);

    /**
     * Checks if a branch name is already taken within a specific facility (case-insensitive) to prevent duplicates during creation.
     * Code Review: COMPLETED
     */
    boolean existsByFacilityIdAndNameIgnoreCaseAndIsActiveTrue(Long facilityId, String name);

    /**
     * Checks if a branch name is taken by *another* branch in the same facility, used during rename operations.
     * Code Review: COMPLETED
     */
    boolean existsByFacilityIdAndNameIgnoreCaseAndBranchIdNotAndIsActiveTrue(Long facilityId, String name, Long branchId);

    /**
     * Efficiently checks if a specific branch exists, belongs to the facility, and is currently marked as active.
     * Code Review: COMPLETED
     */
    @Query("SELECT COUNT(b) > 0 FROM BranchEntity b WHERE b.facilityId = :facilityId AND b.branchId = :branchId AND b.isActive = true")
    boolean isBranchActive(@Param("facilityId") Long facilityId, @Param("branchId") Long branchId);

    /**
     * Fetches a specific branch while strictly validating that it belongs to the provided facility ID (Security Check).
     * Code Review: COMPLETED
     */
    Optional<BranchEntity> findByFacilityIdAndBranchId(Long facilityId, Long branchId);
}