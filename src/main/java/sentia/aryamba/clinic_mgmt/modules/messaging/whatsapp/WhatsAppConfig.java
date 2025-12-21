package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for WhatsApp settings.
 * Mtalkz specific configuration.
 * 
 * Configure in application.properties:
 * <pre>
 * whatsapp.mtalks.api-key=YOUR_API_KEY
 * whatsapp.mtalks.source=YOUR_SOURCE
 * whatsapp.mtalks.base-url=https://msg.mtalkz.com/V2
 * whatsapp.mtalks.connect-timeout-ms=30000
 * whatsapp.mtalks.read-timeout-ms=60000
 * whatsapp.mtalks.mock=true  # Set to false for production
 * </pre>
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "whatsapp.mtalks")
public class WhatsAppConfig {

    private String apiKey;
    /**
     * Source assigned to your account (similar to senderId).
     */
    private String source;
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
