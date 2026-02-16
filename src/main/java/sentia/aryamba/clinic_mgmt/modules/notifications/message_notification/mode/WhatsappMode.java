package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config.WaMessengerConfig;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.WhatsAppTemplateBuilder;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerParams;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.NotificationAuditLogger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Class of WhatsApp API Integration
@Slf4j
public class WhatsappMode extends NotificationMode {

    public final NotificationAuditLogger notificationAuditLogger;
    private final WaMessengerConfig waMessengerConfig;

    public WhatsappMode(MessengerParams messengerParams, WaMessengerConfig waMessengerConfig, NotificationAuditLogger notificationAuditLogger) {
        super(messengerParams);
        this.waMessengerConfig = waMessengerConfig;
        this.notificationAuditLogger = notificationAuditLogger;
    }

    @Override
    public void send() {
        if (!waMessengerConfig.isWhatsAppEnabled()) {
            log.info("Whatsapp notification is Disabled");
            return;
        }
        try {
            // ---------------- HEADERS ----------------
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-api-key", waMessengerConfig.getApiKey());
            WhatsAppTemplateBuilder builder = new WhatsAppTemplateBuilder(messengerParams);
            Map<String, Object> body = builder.build();
            // ---------------- API CALL ----------------
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            String url = waMessengerConfig.getBaseUrl() + waMessengerConfig.getSubUrl() + waMessengerConfig.getChannelId() + "/messages";

            // Sample curl payload
            ObjectMapper mapper = new ObjectMapper();
            String jsonBody = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(body);

            String curl =
                    "curl --location '" + url + "' \\\n" + "--header 'Content-Type: application/json' \\\n" + "--header 'x-api-key: " + waMessengerConfig.getApiKey() + "' \\\n"
                            + "--data '" + jsonBody.replace("'", "\\'") + "'";

            log.info("WhatsApp CURL Payload:\n{}", curl);


            //Todo add WebHook and log its response.
       //     ResponseEntity<String> response = messengerParams.getRestTemplate().postForEntity(url, request, String.class);

            //      log.info("WhatsApp Sent Successfully: {}", response.getBody());

        } catch (Exception e) {
            log.error("WhatsApp Sending Failed", e);
        }
    }
}
