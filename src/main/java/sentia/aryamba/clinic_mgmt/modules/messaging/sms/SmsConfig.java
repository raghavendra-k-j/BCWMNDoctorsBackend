package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for SMS settings.
 * Mtalkz specific configuration.
 * 
 * Configure in application.properties:
 * <pre>
 * sms.mtalks.api-key=YOUR_API_KEY
 * sms.mtalks.sender-id=YOUR_SENDER_ID
 * sms.mtalks.base-url=https://msg.mtalkz.com/V2
 * sms.mtalks.connect-timeout-ms=30000
 * sms.mtalks.read-timeout-ms=60000
 * sms.mtalks.mock=true  # Set to false for production
 * </pre>
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "sms.mtalks")
public class SmsConfig {

    private String apiKey;
    private String senderId;
    private String baseUrl = "https://msg.mtalkz.com/V2";
    
    /**
     * Connection timeout in milliseconds.
     */
    private int connectTimeoutMs = 30000;
    
    /**
     * Read timeout in milliseconds.
     */
    private int readTimeoutMs = 60000;
    
    /**
     * Whether to use the mock sender instead of the real API.
     */
    private boolean mock = false;
}
