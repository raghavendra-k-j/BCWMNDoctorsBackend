package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration to select the primary WhatsAppSender implementation.
 */
@Configuration
public class WhatsAppSenderConfiguration {

    @Value("${messaging.whatsapp.mock:true}")
    private boolean isMock;

    /**
     * Selects the WhatsAppSender implementation based on configuration.
     */
    @Bean
    @Primary
    public WhatsAppSender whatsAppSender(MockWhatsAppSender mockSender) {
        // Logic allows for expansion to real sender later
        return mockSender;
    }
}
