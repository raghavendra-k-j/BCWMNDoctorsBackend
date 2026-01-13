package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request object for sending an email.
 */
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class EmailSenderReq {

    //#region Fields

    /**
     * Recipient email address.
     */
    @NotBlank
    @Email
    private String to;

    /**
     * Email subject line.
     */
    @NotBlank
    private String subject;

    /**
     * Email body content (can be HTML or plain text based on type).
     */
    @NotBlank
    private String body;

    /**
     * Type of email content (HTML or TEXT).
     * Defaults to HTML if not specified.
     */
    @NotNull
    private EmailType type = EmailType.HTML;

    //#endregion
}
