package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.MtalksApiResponse;

import java.time.Duration;

/**
 * Real implementation of WhatsAppSender using Mtalkz API.
 * 
 * <p>Features:</p>
 * <ul>
 *   <li>Configurable connection and read timeouts</li>
 *   <li>Type-safe response handling</li>
 *   <li>HTTPS by default</li>
 * </ul>
 */
@Slf4j
@Service("mtalksWhatsAppSender")
public class MtalksWhatsAppSender implements WhatsAppSender {

    private final WhatsAppConfig config;
    private final RestTemplate restTemplate;

    public MtalksWhatsAppSender(WhatsAppConfig config, RestTemplateBuilder restTemplateBuilder) {
        this.config = config;
        this.restTemplate = restTemplateBuilder
                .connectTimeout(Duration.ofMillis(config.getConnectTimeoutMs()))
                .readTimeout(Duration.ofMillis(config.getReadTimeoutMs()))
                .build();
    }

    @Override
    public WhatsAppSenderRes sendWhatsApp(WhatsAppSenderReq request) {
        try {
            log.debug("Sending WhatsApp via Mtalkz to: {}", request.getTo());

            if (config.getApiKey() == null || config.getSource() == null) {
                log.error("WhatsApp Configuration missing (ApiKey or Source)");
                return WhatsAppSenderRes.failure("Configuration missing");
            }

            // Build URL: https://msg.mtalkz.com/V2/http-waapi.php
            String url = config.getBaseUrl() + "/http-waapi.php";

            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                    .queryParam("apikey", config.getApiKey())
                    .queryParam("source", config.getSource())
                    .queryParam("number", request.getTo())
                    .queryParam("message", request.getMessage())
                    .queryParam("format", "json");

            ResponseEntity<MtalksApiResponse> response = restTemplate.getForEntity(
                    builder.toUriString(), 
                    MtalksApiResponse.class
            );
            
            MtalksApiResponse body = response.getBody();
            if (body == null) {
                log.error("Empty response from Mtalkz WhatsApp API");
                return WhatsAppSenderRes.failure("Empty response from WhatsApp provider");
            }

            if (body.isSuccess()) {
                log.debug("WhatsApp message sent successfully. MsgId: {}", body.getMsgid());
                return WhatsAppSenderRes.success(body.getMsgid());
            } else {
                log.error("Failed to send WhatsApp message. Status: {}, Message: {}", body.getStatus(), body.getMessage());
                return WhatsAppSenderRes.failure("Provider Error: " + body.getStatus() + " - " + body.getMessage());
            }

        } catch (Exception e) {
            log.error("Exception sending WhatsApp message: {}", e.getMessage(), e);
            return WhatsAppSenderRes.failure("Internal Error: " + e.getMessage());
        }
    }
}
