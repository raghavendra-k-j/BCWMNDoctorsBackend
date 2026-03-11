package sentia.aryamba.clinic_mgmt.modules.notification.senders;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.thymeleaf.context.Context;

import java.util.List;

/**
 * Interface for email sending functionality.
 * Code Review: COMPLETED
 */
@Validated
public interface EmailSender {

    /**
     * Send an email with direct parameters (uses default config from application.properties).
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmail(@NotBlank @Email String to, @NotBlank String subject, @NotBlank String body);

    /**
     * Send an email with direct parameters and custom configuration.
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmail(@NotNull EmailConfig config, @NotBlank @Email String to, @NotBlank String subject, @NotBlank String body);

    /**
     * Send an email using a template (uses default config from application.properties).
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmailFromTemplate(@NotBlank @Email String to, @NotBlank String templateId, @NotNull Context context);

    /**
     * Send an email using a template with context object (uses default config, converts object to Context internally).
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmailFromTemplate(@NotBlank @Email String to, @NotBlank String templateId, @NotNull Object contextObject);

    /**
     * Send an email using a template with custom configuration.
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmailFromTemplate(@NotNull EmailConfig config, @NotBlank @Email String to, @NotBlank String templateId, @NotNull Context context);

    /**
     * Send an email with direct parameters and attachments (uses default config from application.properties).
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmail(@NotBlank @Email String to, @NotBlank String subject, @NotBlank String body, List<EmailAttachment> attachments);

    /**
     * Send an email with direct parameters, custom configuration and attachments.
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmail(@NotNull EmailConfig config, @NotBlank @Email String to, @NotBlank String subject, @NotBlank String body, List<EmailAttachment> attachments);

    /**
     * Send an email using a template with attachments (uses default config from application.properties).
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmailFromTemplate(@NotBlank @Email String to, @NotBlank String templateId, @NotNull Context context, List<EmailAttachment> attachments);

    /**
     * Send an email using a template with custom configuration and attachments.
     * @return response indicating success or failure
     */
    EmailSenderRes sendEmailFromTemplate(@NotNull EmailConfig config, @NotBlank @Email String to, @NotBlank String templateId, @NotNull Context context, List<EmailAttachment> attachments);
}