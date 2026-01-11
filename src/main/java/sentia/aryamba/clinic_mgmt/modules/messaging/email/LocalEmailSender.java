package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Local implementation of EmailSender that uses Spring's JavaMailSender.
 * Uses the spring.mail.* configuration from application.properties.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LocalEmailSender implements EmailSender {

    //#region Fields

    private final JavaMailSender mailSender;
    private final LocalEmailConfig config;

    @Value("${spring.mail.username}")
    private String fromEmail;

    //#endregion

    //#region Implementation

    /**
     * Send an email using the configured SMTP server.
     *
     * @param request the email request containing recipient, subject, body, and type
     * @return EmailSenderRes indicating success or failure
     */
    @Override
    public EmailSenderRes sendEmail(EmailSenderReq request) {
        try {
            log.debug("Attempting to send email to: {}", request.getTo());

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Set sender - use spring.mail.username with optional display name
            if (config.getFromName() != null && !config.getFromName().isBlank()) {
                helper.setFrom(fromEmail, config.getFromName());
            } else {
                helper.setFrom(fromEmail);
            }

            // Set recipient
            helper.setTo(request.getTo());

            // Set subject
            helper.setSubject(request.getSubject());

            // Set body based on email type
            EmailType emailType = request.getType() != null ? request.getType() : EmailType.HTML;
            boolean isHtml = emailType == EmailType.HTML;
            helper.setText(request.getBody(), isHtml);

            // Send the email
            mailSender.send(message);

            log.debug("Email sent successfully to: {}", request.getTo());
            return EmailSenderRes.success();

        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", request.getTo(), e.getMessage(), e);
            return EmailSenderRes.failure();
        } catch (Exception e) {
            log.error("Unexpected error while sending email: {}", e.getMessage(), e);
            return EmailSenderRes.failure();
        }
    }

    //#endregion
}
