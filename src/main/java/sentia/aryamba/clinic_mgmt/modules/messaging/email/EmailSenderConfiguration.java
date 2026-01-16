package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration to select the primary EmailSender implementation.
 * 
 * <p>Mirrors the configuration pattern used for SMS and WhatsApp senders,
 * allowing switching between real and mock implementations via configuration.</p>
 */
@Configuration
public class EmailSenderConfiguration {

    @Value("${messaging.email.mock:false}")
    private boolean isMock;

    /**
     * Selects the EmailSender implementation based on configuration.
     */
    @Bean
    @Primary
    public EmailSender emailSender(LocalEmailSender localSender, MockEmailSender mockSender) {
        if (isMock) {
            return mockSender;
        }
        return localSender;
    }
}
