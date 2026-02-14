package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.webhookController;

import com.fasterxml.jackson.databind.JsonNode;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
@Tag(name = "Webhook", description = "Webhook controller for 3rd party vendor")
public class NotificationMessengerWebhookController {
    @PostMapping("/whatsapp")
    public ResponseEntity<String> webhook(@RequestBody JsonNode payload) {
        //Todo to implement the Handling part once got confirmation from the MTalkZ
        String messageId = payload.path("message_id").asText(null);
        String status = payload.path("status").asText(null);

        return ResponseEntity.ok("OK");
    }

}
