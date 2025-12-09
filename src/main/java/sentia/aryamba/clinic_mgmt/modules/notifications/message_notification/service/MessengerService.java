package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.constants.MessengerConstants;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class MessengerService {
    final RestTemplate restTemplate;
    final String receiverPhoneNumber;
    final String templateId;
    final List<String> params;
    private final String apiKey = MessengerConstants.apiKey;
    private final String channelId = MessengerConstants.channelId;
    private final String baseUrl = MessengerConstants.baseUrl;
    private final String subUrl = MessengerConstants.subUrl;
    private final String senderNumber = MessengerConstants.senderNumber;

    public MessengerService(String receiverPhoneNumber, String templateId, List<String> params) {
        this.restTemplate = new RestTemplate();
        this.receiverPhoneNumber = receiverPhoneNumber;
        this.templateId = templateId;
        this.params = params;
    }


    public void sendWhatsapp() {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-API-KEY", apiKey);
            Map<String, Object> body = new HashMap<>();
            body.put("sender", senderNumber);
            body.put("to", receiverPhoneNumber);
            body.put("template_id", templateId);
            body.put("params", params);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            String url = baseUrl + subUrl + channelId + "/messages";

            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            log.info("WhatsApp Sent Successfully: {}", response.getBody());

        } catch (Exception e) {
            log.error("WhatsApp Sending Failed: {}", e.getMessage(), e);
        }
    }

}
