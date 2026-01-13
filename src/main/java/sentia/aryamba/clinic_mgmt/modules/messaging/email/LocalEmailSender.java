package sentia.aryamba.clinic_mgmt.modules.messaging.email;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.exceptions.ConfigurationException;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.MessagingConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.EmailConfig;
import org.springframework.mail.javamail.JavaMailSenderImpl;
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
    private final MessagingConfigHelper messagingConfigHelper;

    @Value("${spring.mail.username}")
    private String fromEmail;

    //#endregion

    //#region Implementation

    /**
     * Send an email using the configured SMTP server.
     */
    @Override
    public EmailSenderRes sendEmail(EmailSenderReq request) {
        return performSend(mailSender, request, fromEmail, config.getFromName());
    }

    /**
     * Send an email using the configured SMTP server for the specified facility.
     */
    @Override
    public EmailSenderRes sendEmail(Long facilityId, EmailSenderReq request) {
        try {
            EmailConfig fConfig = messagingConfigHelper.getEmailConfig(facilityId);
            
            // Create sender directly (no caching)
            JavaMailSender sender = createSender(fConfig);
            
            // For facility specific sender, the 'from' email is usually the username
            String fFromEmail = fConfig.getUsername();
            String fFromName = fConfig.getFromName();
            
            return performSend(sender, request, fFromEmail, fFromName);
        } catch (ConfigurationException e) {
            log.warn("No email config for facility {}, using default sender", facilityId);
            return sendEmail(request);
        } catch (Exception e) {
            log.error("Failed to create/use facility email sender for facility {}: {}", facilityId, e.getMessage(), e);
            return sendEmail(request);
        }
    }

    //#endregion

    //#region Private Helpers

    /**
     * Common helper to perform the actual email sending.
     */
    private EmailSenderRes performSend(JavaMailSender sender, EmailSenderReq request, String fromEmail, String fromName) {
        try {
            log.debug("Attempting to send email to: {}", request.getTo());

            jakarta.mail.internet.MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Set sender
            if (fromName != null && !fromName.isBlank()) {
                helper.setFrom(fromEmail, fromName);
            } else {
                helper.setFrom(fromEmail);
            }

            // Set recipient
            helper.setTo(request.getTo());

            // Set subject
            helper.setSubject(request.getSubject());

            // Set body
            EmailType emailType = request.getType() != null ? request.getType() : EmailType.HTML;
            boolean isHtml = emailType == EmailType.HTML;
            helper.setText(request.getBody(), isHtml);

            // Send
            sender.send(message);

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

    /**
     * Create a JavaMailSenderImpl from facility configuration.
     */
    private JavaMailSender createSender(EmailConfig config) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(config.getHost());
        sender.setPort(config.getPort());
        sender.setUsername(config.getUsername());
        sender.setPassword(config.getPassword());
        
        String protocol = config.getProtocol();
        if (protocol == null || protocol.isBlank()) {
            protocol = "smtp";
        }
        sender.setProtocol(protocol);

        if (config.getProperties() != null) {
            sender.setJavaMailProperties(config.getProperties());
        }
        
        return sender;
    }
}
