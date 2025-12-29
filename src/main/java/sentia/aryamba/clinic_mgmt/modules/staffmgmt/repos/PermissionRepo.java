package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.PermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.projs.PermissionWithGroupProj;

import java.util.List;
import java.util.Set;

@Repository
public interface PermissionRepo extends JpaRepository<PermissionEntity, String> {

    @Query("""
                SELECT new sentia.aryamba.clinic_mgmt.modules.staffmgmt.projs.PermissionWithGroupProj(
                    g.permissionGroupId,
                    g.name,
                    g.displayOrder,
                    p.permissionId,
                    p.name,
                    p.description,
                    p.implicitIds,
                    p.displayOrder
                )
                FROM RoleTypePermissionEntity rtp
                JOIN PermissionEntity p ON p.permissionId = rtp.permissionId
                JOIN PermissionGroupEntity g ON g.permissionGroupId = p.permissionGroupId
                WHERE rtp.roleType = :roleType
                ORDER BY g.displayOrder ASC, g.name ASC,
                         p.displayOrder ASC, p.name ASC
            """)
    List<PermissionWithGroupProj> findPermissionsWithGroup(@Param("roleType") RoleType roleType);

    long countByPermissionIdIn(Set<String> requestedPermissionIds);

    long countByPermissionGroupId(String permissionGroupId);
}