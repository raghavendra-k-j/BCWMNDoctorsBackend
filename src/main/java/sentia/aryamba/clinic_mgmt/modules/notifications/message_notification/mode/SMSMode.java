package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config.SmsMessengerConfig;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamAndType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerParams;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.NotificationAuditLogger;

import java.util.HashMap;
import java.util.Map;

// Class of SMS API Integration
@Slf4j
public class SMSMode extends NotificationMode {

    final private SmsMessengerConfig smsMessengerConfig;
    public final NotificationAuditLogger notificationAuditLogger;

    public SMSMode(MessengerParams messengerParams, SmsMessengerConfig smsMessengerConfig, NotificationAuditLogger notificationAuditLogger) {
        super(messengerParams);
        this.smsMessengerConfig = smsMessengerConfig;
        this.notificationAuditLogger = notificationAuditLogger;
    }

    @Override
    public void send() {
        if (!smsMessengerConfig.isSmsEnabled()) {
            log.info("SMS notification is Disabled");
            return;
        }
        try {
            final RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, Object> body = new HashMap<>();
            body.put("apikey", smsMessengerConfig.getApiKey());                 // OOJ9FJsG8Lp8HnEj
            body.put("senderid", smsMessengerConfig.getSenderId());
            body.put("number", messengerParams.getReceiverPhoneNumber());
            body.put("template_id", messengerParams.getTemplateName());
            body.put("format", "json");

            Map<String, Object> custom = new HashMap<>();
            for (int i = 0; i < messengerParams.getParams().size(); i++) {
                ParamAndType paramAndType = messengerParams.getParams().get(i);
                String value = paramAndType.getVarValue();
                if (paramAndType.getVarRef()==ParamType.STATIC_URL) {
                    custom.put("var" + (i + 1), smsMessengerConfig.getRedirectUrl());
                } else {
                    custom.put("var" + (i + 1), value);
                }
            }
            body.put("custom", custom);
            String deepLinkUrl = messengerParams.getDeeplinkUrl();
            if (deepLinkUrl!=null) {
                body.put("shortlink", 1);
                body.put("originalurl", messengerParams.getDeeplinkUrl());
            }

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            String url = smsMessengerConfig.getBaseUrl() + smsMessengerConfig.getSubUrl();

            // sample curl payload
            ObjectMapper objectMapper = new ObjectMapper();
            String jsonBody = objectMapper.writeValueAsString(body);

            String curl = "curl --location '" + url + "' \\\n" +
                    "--header 'Content-Type: application/json' \\\n" +
                    "--data '" + jsonBody.replace("'", "\\'") + "'";

            log.info("SMS CURL Payload:\n{}", curl);


       //     ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
//            if (response.getStatusCode()==HttpStatusCode.valueOf(200)) {
//                log.info("SMS sent successfully: {}", response.getBody());
//            } else {
//                log.error("SMS failed to send {} with Status code {}", response.getBody(), response.getStatusCode());
//            }

        } catch (Exception e) {
            log.error("SMS sending failed: {}", e.getMessage(), e);
        }
    }
}
