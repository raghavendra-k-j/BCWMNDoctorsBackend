package sentia.aryamba.clinic_mgmt.modules.emailconfig.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sentia.aryamba.clinic_mgmt.modules.emailconfig.entity.EmailConfig;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

public interface EmailConfigRepository extends JpaRepository<EmailConfig, String>, JpaSpecificationExecutor<EmailConfig> {
}
