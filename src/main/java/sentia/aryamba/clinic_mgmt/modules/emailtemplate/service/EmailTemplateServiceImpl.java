package sentia.aryamba.clinic_mgmt.modules.emailtemplate.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity.EmailTemplate;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.repository.EmailTemplateRepository;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.service.interfaces.EmailTemplateCURDService;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.service.interfaces.EmailTemplateService;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityException;
import sentia.aryamba.clinic_mgmt.modules.facility.exception.FacilityNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;

@Service
public class EmailTemplateServiceImpl implements EmailTemplateCURDService, EmailTemplateService {

    @Autowired
    EmailTemplateRepository emailTemplateRepository;

    @Override
    public EmailTemplate createEmailTemplate(EmailTemplate emailTemplate) {
        return emailTemplateRepository.save(emailTemplate);

    }

    @Override
    public EmailTemplate updateEmailTemplate(Integer emailTempId, EmailTemplate emailTemplate) {
        EmailTemplate existing = emailTemplateRepository.findById(String.valueOf(emailTempId))
                .orElseThrow(() -> new FacilityException(""+emailTempId));

        existing.setEmailTempBodyHtml(emailTemplate.getEmailTempBodyHtml());
        existing.setEmailTempSubject(emailTemplate.getEmailTempSubject());
        existing.setEmailTempPlaceholders(emailTemplate.getEmailTempPlaceholders());
        existing.setUpdatedBy(emailTemplate.getUpdatedBy());
        return emailTemplateRepository.save(existing);
    }

    @Override
    public EmailTemplate getEmailTemplateById(Integer emailTempId) {
        return emailTemplateRepository.findById(String.valueOf(emailTempId))
                .orElseThrow(() -> new FacilityNotFoundException(emailTempId));
    }

    @Override
    public Page<EmailTemplate> getAllEmailTemplates(Pageable pageable, String search, String useCase, String status) {

        if(search!=null && !search.isBlank() && search.trim().length()>0)
        {
            if(useCase !=null && status !=null)
            {
                return emailTemplateRepository.findByNotificationIdAndEmailTempSubjectContainingIgnoreCase(useCase,search,pageable);
            }

        }else {

            if(useCase !=null && !useCase.isBlank())
            return emailTemplateRepository.findByNotificationId(useCase,pageable);
            else
                return emailTemplateRepository.findAll(pageable);

        }
        return emailTemplateRepository.findAll(pageable);
    }
}
