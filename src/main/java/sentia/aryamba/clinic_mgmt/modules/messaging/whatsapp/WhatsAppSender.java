package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

/**
 * Interface for WhatsApp sending functionality.
 */
public interface WhatsAppSender {

    /**
     * Send a WhatsApp message.
     */
    @SuppressWarnings("UnusedReturnValue")
    WhatsAppSenderRes sendWhatsApp(
            WhatsAppSenderReq request);

    /**
     * Send a WhatsApp message with facility context.
     */
    default WhatsAppSenderRes sendWhatsApp(Long facilityId, WhatsAppSenderReq request) {
        return sendWhatsApp(request);
    }
}
