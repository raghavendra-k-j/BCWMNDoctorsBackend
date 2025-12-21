package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.MtalksApiResponse;

import java.time.Duration;

/**
 * Real implementation of SmsSender using Mtalkz API.
 * 
 * <p>Features:</p>
 * <ul>
 *   <li>Configurable connection and read timeouts</li>
 *   <li>Type-safe response handling</li>
 *   <li>HTTPS by default</li>
 * </ul>
 */
@Slf4j
@Service("mtalksSmsSender")
public class MtalksSmsSender implements SmsSender {

    private final SmsConfig config;
    private final RestTemplate restTemplate;

    public MtalksSmsSender(SmsConfig config, RestTemplateBuilder restTemplateBuilder) {
        this.config = config;
        this.restTemplate = restTemplateBuilder
                .connectTimeout(Duration.ofMillis(config.getConnectTimeoutMs()))
                .readTimeout(Duration.ofMillis(config.getReadTimeoutMs()))
                .build();
    }

    @Override
    public SmsSenderRes sendSms(SmsSenderReq request) {
        try {
            log.debug("Sending SMS via Mtalkz to: {}", request.getTo());

            if (config.getApiKey() == null || config.getSenderId() == null) {
                log.error("SMS Configuration missing (ApiKey or SenderId)");
                return SmsSenderRes.failure("Configuration missing");
            }

            // Build URL: https://msg.mtalkz.com/V2/http-api.php
            String url = config.getBaseUrl() + "/http-api.php";

            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url)
                    .queryParam("apikey", config.getApiKey())
                    .queryParam("senderid", config.getSenderId())
                    .queryParam("number", request.getTo())
                    .queryParam("message", request.getMessage())
                    .queryParam("format", "json");

            if (request.getTemplateId() != null) {
                builder.queryParam("tempid", request.getTemplateId());
            }

            ResponseEntity<MtalksApiResponse> response = restTemplate.getForEntity(
                    builder.toUriString(), 
                    MtalksApiResponse.class
            );
            
            MtalksApiResponse body = response.getBody();
            if (body == null) {
                log.error("Empty response from Mtalkz");
                return SmsSenderRes.failure("Empty response from SMS provider");
            }

            if (body.isSuccess()) {
                log.debug("SMS sent successfully. MsgId: {}", body.getMsgid());
                return SmsSenderRes.success(body.getMsgid());
            } else {
                log.error("Failed to send SMS. Status: {}, Message: {}", body.getStatus(), body.getMessage());
                return SmsSenderRes.failure("Provider Error: " + body.getStatus() + " - " + body.getMessage());
            }

        } catch (Exception e) {
            log.error("Exception sending SMS: {}", e.getMessage(), e);
            return SmsSenderRes.failure("Internal Error: " + e.getMessage());
        }
    }
}
