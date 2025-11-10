package sentia.aryamba.clinic_mgmt.modules.emailconfig.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.emailconfig.entity.EmailConfig;
import sentia.aryamba.clinic_mgmt.modules.emailconfig.repository.EmailConfigRepository;
import sentia.aryamba.clinic_mgmt.modules.emailconfig.service.interfaces.EmailConfigCURDService;

@Service
public class EmailConfigSericeImpl implements EmailConfigCURDService {

    @Autowired
    EmailConfigRepository emailConfigRepository;
    @Override
    public EmailConfig createEmailConfig(EmailConfig emailConfig) {
        return emailConfigRepository.save(emailConfig);

    }
}
