package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request object for sending an email.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailSenderReq {

    /**
     * Recipient email address.
     */
    @NotBlank(message = "Recipient email address is required")
    @Email(message = "Invalid email address format")
    private String to;

    /**
     * Email subject line.
     */
    @NotBlank(message = "Email subject is required")
    private String subject;

    /**
     * Email body content (can be HTML or plain text based on type).
     */
    @NotBlank(message = "Email body is required")
    private String body;

    /**
     * Type of email content (HTML or TEXT).
     * Defaults to HTML if not specified.
     */
    @NotNull(message = "Email type is required")
    @Builder.Default
    private EmailType type = EmailType.HTML;
}
