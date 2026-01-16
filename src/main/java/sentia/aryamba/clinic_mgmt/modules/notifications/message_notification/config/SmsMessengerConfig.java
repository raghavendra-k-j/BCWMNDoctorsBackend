package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config;

import lombok.Getter;

// Configuration class for SMS Messenger API integration
// Only Getter is required. No Setter
@Getter
public class SmsMessengerConfig {
    private final String apiKey = "OOJ9FJsG8Lp8HnEj";
    private final String baseUrl = "https://msgn.mtalkz.com/";
    private final String subUrl = "api-with-templateid";
    private final String senderId = "WMNDRS";
    private final String redirectUrl = "http://1mt.in/" + senderId + "/{short}";
}
