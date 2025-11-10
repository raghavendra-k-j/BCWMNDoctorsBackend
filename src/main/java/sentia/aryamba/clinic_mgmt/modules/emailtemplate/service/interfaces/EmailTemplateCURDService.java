package sentia.aryamba.clinic_mgmt.modules.emailtemplate.service.interfaces;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity.EmailTemplate;

public interface EmailTemplateCURDService {

    EmailTemplate createEmailTemplate(EmailTemplate emailTemplate);

    EmailTemplate updateEmailTemplate(Integer emailTempId, EmailTemplate emailTemplate);

    EmailTemplate getEmailTemplateById(Integer emailTempId);

    Page<EmailTemplate> getAllEmailTemplates(Pageable pageable, String search, String useCase, String status);
}
