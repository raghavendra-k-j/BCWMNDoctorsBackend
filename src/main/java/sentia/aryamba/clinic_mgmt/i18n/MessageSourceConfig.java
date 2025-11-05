package sentia.aryamba.clinic_mgmt.i18n;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MessageSourceConfig {

    @Bean
    public AppMessageSource messageSource() {
        return new AppMessageSource();
    }

}
