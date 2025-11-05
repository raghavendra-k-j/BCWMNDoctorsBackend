package sentia.aryamba.clinic_mgmt.modules.usermgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.RoleEntity;

import java.util.Optional;

@Repository
public interface RoleRepo extends JpaRepository<RoleEntity, Long>, QueryRolesRepo {
    Optional<RoleEntity> findByFacilityIdAndBranchIdAndId(Long facilityId, Long branchId, Long id);
    boolean existsByFacilityIdAndBranchIdAndName(Long facilityId, Long branchId, String name);
    boolean existsByFacilityIdAndBranchIdAndNameAndIdNot(Long facilityId, Long branchId, String name, Long id);
}
