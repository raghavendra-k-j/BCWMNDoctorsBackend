package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleTypePermissionEntity;

@Repository
public interface RoleTypePermissionRepo extends JpaRepository<RoleTypePermissionEntity, Long> {

}
