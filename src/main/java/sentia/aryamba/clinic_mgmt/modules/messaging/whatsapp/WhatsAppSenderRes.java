package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import lombok.Builder;
import lombok.Data;

/**
 * Response object for WhatsApp sending result.
 */
@Data
@Builder
public class WhatsAppSenderRes {

    private boolean success;
    private String message;
    private String msgId;

    public static WhatsAppSenderRes success(String msgId) {
        return WhatsAppSenderRes.builder()
                .success(true)
                .msgId(msgId)
                .message("WhatsApp message submitted successfully")
                .build();
    }

    public static WhatsAppSenderRes failure(String message) {
        return WhatsAppSenderRes.builder()
                .success(false)
                .message(message)
                .build();
    }
}
