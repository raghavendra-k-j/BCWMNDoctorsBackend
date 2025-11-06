package sentia.aryamba.clinic_mgmt.modules.usermgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.PermissionGroupEntity;

@Repository
public interface PermissionGroupRepo extends JpaRepository<PermissionGroupEntity, String> {
    
}
