package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

/**
 * Interface for WhatsApp sending functionality.
 */
public interface WhatsAppSender {

    /**
     * Send a WhatsApp message based on the provided request.
     *
     * @param request the WhatsApp request containing recipient number and message
     * @return WhatsAppSenderRes indicating success or failure
     */
    @SuppressWarnings("UnusedReturnValue")
    WhatsAppSenderRes sendWhatsApp(
            WhatsAppSenderReq request);
}
