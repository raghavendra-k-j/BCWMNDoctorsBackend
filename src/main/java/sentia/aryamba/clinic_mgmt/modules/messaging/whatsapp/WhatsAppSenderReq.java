package sentia.aryamba.clinic_mgmt.modules.messaging.whatsapp;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request object for sending a WhatsApp message.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WhatsAppSenderReq {

    /**
     * Destination mobile number.
     * Can be comma separated for multiple recipients.
     */
    @NotBlank
    private String to;

    /**
     * The message content to send.
     */
    @NotBlank
    private String message;
}
