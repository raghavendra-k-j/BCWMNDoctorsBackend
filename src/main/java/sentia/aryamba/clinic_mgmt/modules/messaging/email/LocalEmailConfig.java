package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for local email sender settings.
 * SMTP settings and from email are handled by Spring's spring.mail.* properties.
 * 
 * Configure in application.properties:
 * <pre>
 * email.local.from-name=Your Application Name
 * email.local.mock=true  # Set to false for production
 * </pre>
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "email.local")
public class LocalEmailConfig {

    /**
     * Display name for the sender (optional).
     * Will appear as "From Name <from@email.com>"
     */
    private String fromName;
    
    /**
     * Whether to use the mock sender instead of the real SMTP sender.
     */
    private boolean mock = false;
}
