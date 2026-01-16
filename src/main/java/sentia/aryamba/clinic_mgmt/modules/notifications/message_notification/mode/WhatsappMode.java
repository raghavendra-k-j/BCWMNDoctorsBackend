package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config.WaMessengerConfig;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.ParamAndType;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerParams;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Class of Whatsapp API Integration
@Slf4j
public class WhatsappMode extends NotificationMode {

    final private WaMessengerConfig waMessengerConfig = new WaMessengerConfig();

    public WhatsappMode(MessengerParams messengerParams) {
        super(messengerParams);
    }

    @Override
    public void send() {
        {
            RestTemplate restTemplate = new RestTemplate();
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);

                headers.set("x-api-key", waMessengerConfig.getApiKey());

                Map<String, Object> body = new HashMap<>();
                body.put("messaging_product", "whatsapp");
                body.put("recipient_type", "individual");
                body.put("to", messengerParams.receiverPhoneNumber);
                body.put("type", "template");

                Map<String, Object> language = new HashMap<>();
                language.put("code", "en");

                List<Map<String, Object>> parameters = new ArrayList<>();

                for (ParamAndType value : messengerParams.params) {
                    Map<String, Object> param = new HashMap<>();
                    param.put("type", "text");
                    param.put("text", value.getValue());
                    parameters.add(param);
                }


                Map<String, Object> component = new HashMap<>();
                component.put("type", "body");
                component.put("parameters", parameters);

                Map<String, Object> template = new HashMap<>();
                template.put("name", messengerParams.templateName);
                template.put("language", language);
                template.put("components", List.of(component));

                body.put("template", template);

                HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

                String url = waMessengerConfig.getBaseUrl() + waMessengerConfig.getSubUrl() + waMessengerConfig.getChannelId() + "/messages";

                ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

                log.info("WhatsApp Sent Successfully: {}", response.getBody());

            } catch (Exception e) {
                log.error("WhatsApp Sending Failed: {}", e.getMessage(), e);
            }
        }
    }
}

