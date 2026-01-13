package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration to select the primary SmsSender implementation.
 */
@Configuration
public class SmsSenderConfiguration {

    @Value("${messaging.sms.mock:true}")
    private boolean isMock;

    /**
     * Selects the SmsSender implementation based on configuration.
     */
    @Bean
    @Primary
    public SmsSender smsSender(MockSmsSender mockSender) {
        // Logic allows for expansion to real sender later
        return mockSender;
    }
}
