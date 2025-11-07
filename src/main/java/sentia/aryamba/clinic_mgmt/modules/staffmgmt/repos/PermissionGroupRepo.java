package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.PermissionGroupEntity;

@Repository
public interface PermissionGroupRepo extends JpaRepository<PermissionGroupEntity, String> {
    
}
