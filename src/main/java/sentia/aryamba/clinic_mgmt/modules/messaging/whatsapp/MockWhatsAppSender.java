package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;


/**
 * Mock implementation of WhatsAppSender that just logs the message.
 */
@Slf4j
@Service("mockWhatsAppSender")
@Primary
public class MockWhatsAppSender implements WhatsAppSender {

    //#region Implementation

    /**
     * Mock implementation that simply logs the WhatsApp details to the console.
     */
    @Override
    public WhatsAppSenderRes sendWhatsApp(WhatsAppSenderReq request) {
        log.debug("============== MOCK WHATSAPP SENDER ==============");
        log.debug("To: {}", request.getTo());
        log.debug("Message: {}", request.getMessage());
        log.debug("==================================================");
        
        return WhatsAppSenderRes.success();
    }

    //#endregion
}
