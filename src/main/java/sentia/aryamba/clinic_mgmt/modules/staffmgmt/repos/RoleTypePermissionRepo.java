package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleTypePermissionEntity;

import java.util.List;

@Repository
public interface RoleTypePermissionRepo extends JpaRepository<RoleTypePermissionEntity, Long> {

    List<RoleTypePermissionEntity> findAllByRoleType(RoleType roleType);

    void deleteByPermissionId(String permissionId);

    void deleteByRoleTypeAndPermissionId(RoleType roleType, String permissionId);

    void deleteByRoleType(RoleType roleType);
}
