package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

// Configuration class for SMS Messenger API integration
// Only Getter is required. No Setter
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "sms.messenger")
public class SmsMessengerConfig {

    private String apiKey;
    private String baseUrl;
    private String subUrl;
    private String senderId;
    private boolean smsEnabled;

    public String getRedirectUrl() {
        return "http://1mt.in/" + senderId + "/{short}";
    }
}

