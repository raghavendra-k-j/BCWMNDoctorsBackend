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

    @Query("SELECT b.isActive FROM BranchEntity b WHERE b.facilityId = :facilityId AND b.branchId = :branchId")
    Optional<Boolean> getIsActiveByFacilityIdAndBranchId(Long facilityId, Long branchId);
}
