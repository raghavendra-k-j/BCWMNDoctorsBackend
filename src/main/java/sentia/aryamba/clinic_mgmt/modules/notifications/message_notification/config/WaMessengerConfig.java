package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config;

import lombok.Getter;

// Configuration class for Whatsapp Messenger API integration
// Only Getter is required. No Setter
@Getter
public class WaMessengerConfig {

    private final String apiKey = "d2df1552bcee480fae225085e6743538";
    private final String channelId = "692036071964d800dc1b4c66";
    private final String baseUrl = "https://messaginghub.solutions/relaybridge/";
    private final String subUrl = "api/v1/meta/";
    private final String senderId = "+919902792056";
}
