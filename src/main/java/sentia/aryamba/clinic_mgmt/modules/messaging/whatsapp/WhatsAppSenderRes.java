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

    /**
     * Creates a success response.
     */
    public static WhatsAppSenderRes success() {
        return WhatsAppSenderRes.builder()
                .success(true)
                .build();
    }

    /**
     * Creates a failure response.
     */
    public static WhatsAppSenderRes failure() {
        return WhatsAppSenderRes.builder()
                .success(false)
                .build();
    }
}
