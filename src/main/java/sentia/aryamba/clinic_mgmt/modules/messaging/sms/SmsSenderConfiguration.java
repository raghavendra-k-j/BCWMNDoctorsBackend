package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration to select the primary SmsSender implementation.
 */
@Configuration
public class SmsSenderConfiguration {

    @Bean
    @Primary
    public SmsSender smsSender(SmsConfig config, 
                               MtalksSmsSender mtalksSender, 
                               MockSmsSender mockSender) {
        if (config.isMock()) {
            return mockSender;
        }
        return mtalksSender;
    }
}
