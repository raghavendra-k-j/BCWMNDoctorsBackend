package sentia.aryamba.clinic_mgmt.modules.emailconfig.service.interfaces;

import sentia.aryamba.clinic_mgmt.modules.emailconfig.entity.EmailConfig;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity.EmailTemplate;

public interface EmailConfigCURDService {
    EmailConfig createEmailConfig(EmailConfig emailConfig);

}
