package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;

import java.util.Optional;

@Repository
public interface RoleRepo extends JpaRepository<RoleEntity, Long>, QueryRolesRepo {
    Optional<RoleEntity> findByFacilityIdAndRoleId(Long facilityId, Long roleId);

    boolean existsByFacilityIdAndName(Long facilityId, String name);

    boolean existsByFacilityIdAndNameAndRoleIdNot(Long facilityId, String name, Long roleId);

    @Query("SELECT r.type FROM RoleEntity r WHERE r.roleId = :roleId")
    Optional<RoleType> findRoleTypeByRoleId(@NotNull Long roleId);
}