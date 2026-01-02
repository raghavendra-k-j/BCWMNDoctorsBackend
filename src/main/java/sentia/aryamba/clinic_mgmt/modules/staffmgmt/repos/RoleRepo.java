package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;

import java.util.Optional;

@Repository
public interface RoleRepo extends JpaRepository<RoleEntity, Long>, QueryRolesRepo {
    Optional<RoleEntity> findByFacilityIdAndRoleId(Long facilityId, Long roleId);

    boolean existsByFacilityIdAndName(Long facilityId, String name);

    boolean existsByFacilityIdAndNameAndRoleIdNot(Long facilityId, String name, Long roleId);

}