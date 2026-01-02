package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration to select the primary WhatsAppSender implementation.
 */
@Configuration
public class WhatsAppSenderConfiguration {

    @Bean
    @Primary
    public WhatsAppSender whatsAppSender(WhatsAppConfig config, 
                                         MtalksWhatsAppSender mtalksSender, 
                                         MockWhatsAppSender mockSender) {
        if (config.isMock()) {
            return mockSender;
        }
        return mtalksSender;
    }
}
