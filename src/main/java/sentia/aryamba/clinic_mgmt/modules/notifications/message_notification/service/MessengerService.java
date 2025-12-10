package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.constants.MessengerConstants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class MessengerService {
    final RestTemplate restTemplate;
    final String receiverPhoneNumber;
    final String templateName;
    final List<String> params;
    private final String apiKey = MessengerConstants.apiKey;
    private final String channelId = MessengerConstants.channelId;
    private final String baseUrl = MessengerConstants.baseUrl;
    private final String subUrl = MessengerConstants.subUrl;
    private final String senderNumber = MessengerConstants.senderNumber;

    public MessengerService(String receiverPhoneNumber, String templateName, List<String> params) {
        this.restTemplate = new RestTemplate();
        if (receiverPhoneNumber.length()==10) {
            receiverPhoneNumber = "91" + receiverPhoneNumber;
        }
        this.receiverPhoneNumber = receiverPhoneNumber;
        this.templateName = templateName;
        this.params = params;
    }


    public void sendWhatsapp() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            headers.set("x-api-key", apiKey);

            Map<String, Object> body = new HashMap<>();
            body.put("messaging_product", "whatsapp");
            body.put("recipient_type", "individual");
            body.put("to", receiverPhoneNumber);
            body.put("type", "template");

            Map<String, Object> language = new HashMap<>();
            language.put("code", "en");

            List<Map<String, Object>> parameters = new ArrayList<>();

            for (String value : params) {
                Map<String, Object> param = new HashMap<>();
                param.put("type", "text");
                param.put("text", value);
                parameters.add(param);
            }


            Map<String, Object> component = new HashMap<>();
            component.put("type", "body");
            component.put("parameters", parameters);

            Map<String, Object> template = new HashMap<>();
            template.put("name", templateName);
            template.put("language", language);
            template.put("components", List.of(component));

            body.put("template", template);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            String url = baseUrl + subUrl + channelId + "/messages";

            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            log.info("WhatsApp Sent Successfully: {}", response.getBody());

        } catch (Exception e) {
            log.error("WhatsApp Sending Failed: {}", e.getMessage(), e);
        }
    }


}
