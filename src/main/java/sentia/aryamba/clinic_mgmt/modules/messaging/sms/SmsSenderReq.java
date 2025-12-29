package sentia.aryamba.clinic_mgmt.modules.messaging.sms;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request object for sending an SMS.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SmsSenderReq {

    /**
     * Destination mobile number(s).
     * Can be comma separated for multiple recipients.
     */
    @NotBlank
    private String to;

    /**
     * The message content to send.
     */
    @NotBlank
    private String message;

    /**
     * Optional template ID if required by the provider.
     */
    private String templateId;
}
