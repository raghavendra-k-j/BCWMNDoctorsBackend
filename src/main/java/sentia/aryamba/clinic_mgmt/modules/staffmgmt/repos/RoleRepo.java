package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface RoleRepo extends JpaRepository<RoleEntity, Long>, QueryRolesRepo {
    Optional<RoleEntity> findByFacilityIdAndRoleId(Long facilityId, Long roleId);

    boolean existsByFacilityIdAndName(Long facilityId, String name);

    boolean existsByFacilityIdAndNameAndRoleIdNot(Long facilityId, String name, Long roleId);



    /**
     * Finds which of the given IDs already exist in the database.
     * Used for efficient batch collision checking during ID generation.
     * Code Review: COMPLETED
     */
    @Query("SELECT r.roleId FROM RoleEntity r WHERE r.roleId IN :ids")
    Set<Long> findExistingIdsByIdIn(@Param("ids") List<Long> ids);

    Optional<RoleEntity> findByName(String roleName);

}