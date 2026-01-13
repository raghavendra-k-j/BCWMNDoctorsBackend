package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;


/**
 * Mock implementation of WhatsAppSender that just logs the message.
 */
@Slf4j
@Service("mockWhatsAppSender")
public class MockWhatsAppSender implements WhatsAppSender {

    //#region Implementation

    /**
     * Mock implementation that logs the message.
     */
    @Override
    public WhatsAppSenderRes sendWhatsApp(WhatsAppSenderReq request) {
        log.debug("============== MOCK WHATSAPP SENDER ==============");
        log.debug("To: {}", request.getTo());
        log.debug("Message: {}", request.getMessage());
        log.debug("==================================================");
        
        return WhatsAppSenderRes.success();
    }

    /**
     * Send a WhatsApp message with facility context (Mock).
     */
    @Override
    public WhatsAppSenderRes sendWhatsApp(Long facilityId, WhatsAppSenderReq request) {
        log.debug("============== MOCK WHATSAPP SENDER (Facility: {}) ==============", facilityId);
        log.debug("To: {}", request.getTo());
        log.debug("Message: {}", request.getMessage());
        log.debug("==================================================================");
        return WhatsAppSenderRes.success();
    }

    //#endregion
}
