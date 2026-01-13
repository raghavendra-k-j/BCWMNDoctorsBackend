package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "messaging-templates")
public class MessagingTemplateConfig {

    private boolean dataSeedingEnabled;
    private boolean updateExistingEnabled;

}
