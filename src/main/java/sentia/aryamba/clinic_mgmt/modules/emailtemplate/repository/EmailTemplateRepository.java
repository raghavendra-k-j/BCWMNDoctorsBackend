package sentia.aryamba.clinic_mgmt.modules.emailtemplate.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity.EmailTemplate;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

public interface EmailTemplateRepository  extends JpaRepository<EmailTemplate, String>, JpaSpecificationExecutor<EmailTemplate> {
    Page<EmailTemplate> findByNotificationId(String useCase, Pageable pageable);

    Page<EmailTemplate> findByNotificationIdAndEmailTempSubjectContainingIgnoreCase(String useCase, String search, Pageable pageable);
}
