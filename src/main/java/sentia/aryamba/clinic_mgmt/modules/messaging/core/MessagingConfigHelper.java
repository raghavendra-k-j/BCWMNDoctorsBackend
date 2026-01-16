package sentia.aryamba.clinic_mgmt.modules.messaging.core;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.EmailConfig;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.SmsConfig;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.WhatsAppConfig;

/**
 * Unified helper service for retrieving messaging configurations.
 */
@Service
@RequiredArgsConstructor
public class MessagingConfigHelper {

    private final ConfigService configService;

    /**
     * Retrieves email configuration for a facility.
     */
    public EmailConfig getEmailConfig(Long facilityId) {
        return configService.getObject(facilityId, MessagingConfigKeys.EMAIL_CONFIG, EmailConfig.class);
    }

    /**
     * Retrieves SMS configuration for a facility.
     */
    public SmsConfig getSmsConfig(Long facilityId) {
        return configService.getObject(facilityId, MessagingConfigKeys.SMS_CONFIG, SmsConfig.class);
    }

    /**
     * Retrieves WhatsApp configuration for a facility.
     */
    public WhatsAppConfig getWhatsAppConfig(Long facilityId) {
        return configService.getObject(facilityId, MessagingConfigKeys.WHATSAPP_CONFIG, WhatsAppConfig.class);
    }
}
