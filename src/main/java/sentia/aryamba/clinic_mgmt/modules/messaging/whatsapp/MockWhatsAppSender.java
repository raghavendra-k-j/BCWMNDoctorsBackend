package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Mock implementation of WhatsAppSender that just logs the message.
 */
@Slf4j
@Service("mockWhatsAppSender")
public class MockWhatsAppSender implements WhatsAppSender {

    @Override
    public WhatsAppSenderRes sendWhatsApp(WhatsAppSenderReq request) {
        log.debug("============== MOCK WHATSAPP SENDER ==============");
        log.debug("To: {}", request.getTo());
        log.debug("Message: {}", request.getMessage());
        log.debug("==================================================");
        
        return WhatsAppSenderRes.success("MOCK-WA-" + UUID.randomUUID().toString());
    }
}
