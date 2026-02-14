package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

// Configuration class for Whatsapp Messenger API integration
// Only Getter is required. No Setter
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "wa.messenger")
public class WaMessengerConfig {

    private String apiKey;
    private String channelId;
    private String baseUrl;
    private String subUrl;
    private String senderId;
    private boolean whatsAppEnabled;

    @PostConstruct
    public void debug() {
        System.out.println(">>> WA CONFIG LOADED: " + apiKey);
    }
}

