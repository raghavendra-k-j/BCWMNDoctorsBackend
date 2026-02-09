package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config.WaMessengerConfig;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamAndType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerParams;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.NotificationAuditLogger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Class of WhatsApp API Integration
@Slf4j
public class WhatsappMode extends NotificationMode {

    private final WaMessengerConfig waMessengerConfig;
    public final NotificationAuditLogger notificationAuditLogger;

    public WhatsappMode(MessengerParams messengerParams, WaMessengerConfig waMessengerConfig, NotificationAuditLogger notificationAuditLogger) {
        super(messengerParams);
        this.waMessengerConfig = waMessengerConfig;
        this.notificationAuditLogger = notificationAuditLogger;
    }

    @Override
    public void send() {

        try {
            // ---------------- HEADERS ----------------
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-api-key", waMessengerConfig.getApiKey());

            // ---------------- ROOT BODY ----------------
            Map<String, Object> body = new HashMap<>();
            body.put("messaging_product", "whatsapp");
            body.put("recipient_type", "individual");
            body.put("to", messengerParams.receiverPhoneNumber);
            body.put("type", "template");

            // ---------------- TEMPLATE ----------------
            Map<String, Object> language = Map.of("code", "en");
            List<Map<String, Object>> components = new ArrayList<>();

            // HEADER (MEDIA) – optional
            if (messengerParams.hasHeaderMedia()) {

                Map<String, Object> media = new HashMap<>();
                media.put("link", messengerParams.getMediaLink());

                // filename is mandatory only for document
                if ("document".equalsIgnoreCase(messengerParams.getMediaType())) {
                    media.put("filename", messengerParams.getMediaFileName());
                }

                Map<String, Object> headerParam = new HashMap<>();
                headerParam.put("type", messengerParams.getMediaType());
                headerParam.put(messengerParams.getMediaType(), media);

                Map<String, Object> headerComponent = new HashMap<>();
                headerComponent.put("type", "header");
                headerComponent.put("parameters", List.of(headerParam));

                components.add(headerComponent);
            }

            // BODY (text variables)
            List<Map<String, Object>> bodyParams = new ArrayList<>();

            for (ParamAndType param : messengerParams.getBodyParams()) {
                bodyParams.add(Map.of("type", "text", "text", param.getVarValue()   // MUST be resolved value
                ));
            }


            if (!bodyParams.isEmpty()) {
                Map<String, Object> bodyComponent = new HashMap<>();
                bodyComponent.put("type", "body");
                bodyComponent.put("parameters", bodyParams);
                components.add(bodyComponent);
            }

            // BUTTON (URL button)
            if (messengerParams.hasButton()) {

                Map<String, Object> buttonParam = Map.of("type", "text", "text", messengerParams.getButtonValue() // MUST be resolved value
                );

                Map<String, Object> buttonComponent = new HashMap<>();
                buttonComponent.put("type", "button");
                buttonComponent.put("sub_type", "url");
                buttonComponent.put("index", "0");
                buttonComponent.put("parameters", List.of(buttonParam));

                components.add(buttonComponent);
            }

            // ---------------- FINAL TEMPLATE ----------------
            Map<String, Object> template = new HashMap<>();
            template.put("name", messengerParams.templateName);
            template.put("language", language);
            template.put("components", components);

            body.put("template", template);

            // ---------------- API CALL ----------------
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            String url = waMessengerConfig.getBaseUrl() + waMessengerConfig.getSubUrl() + waMessengerConfig.getChannelId() + "/messages";

            // Sample curl payload
            ObjectMapper mapper = new ObjectMapper();
            String jsonBody = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(body);

            String curl =
                    "curl --location '" + url + "' \\\n" +
                            "--header 'Content-Type: application/json' \\\n" +
                            "--header 'x-api-key: " + waMessengerConfig.getApiKey() + "' \\\n" +
                            "--data '" + jsonBody.replace("'", "\\'") + "'";

            log.info("WhatsApp CURL Payload:\n{}", curl);


            //Todo add WebHook and log its response.
     //       ResponseEntity<String> response = messengerParams.restTemplate.postForEntity(url, request, String.class);

      //      log.info("WhatsApp Sent Successfully: {}", response.getBody());

        } catch (Exception e) {
            log.error("WhatsApp Sending Failed", e);
        }
    }
}
