package sentia.aryamba.clinic_mgmt.modules.facility_branch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;

import java.util.List;
import java.util.Optional;

public interface FacilityBranchRepository extends JpaRepository<FacilityBranch, Integer>, JpaSpecificationExecutor<FacilityBranch> {
    Optional<Facility> findByBranchName(String branch_name);
    boolean existsByBranchName(String branch_name);

    FacilityBranch findByFacilityIdAndBranchIdAndIsActiveTrue(Long facilityId, Long branchId);

    boolean existsByFacilityIdAndBranchIdAndIsActiveTrue(Long facilityId, Long branchId);

    List<FacilityBranch> findByFacilityIdAndIsActiveTrue(Long facilityId);
}