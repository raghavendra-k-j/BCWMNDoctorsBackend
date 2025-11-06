package sentia.aryamba.clinic_mgmt.modules.usermgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.RolePermissionEntity;

@Repository
public interface RolePermissionRepo extends JpaRepository<RolePermissionEntity, Long> {

}
