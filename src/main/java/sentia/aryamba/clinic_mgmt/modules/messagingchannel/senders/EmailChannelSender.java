package sentia.aryamba.clinic_mgmt.modules.messagingchannel.senders;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import sentia.aryamba.clinic_mgmt.config.FileStorageConfig;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Standalone email sender that loads templates from static folder
 * and processes them using Thymeleaf template engine.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class EmailChannelSender {

    private static final String TEMPLATE_SUB_PATH = "messaging-channel/email-templates";
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{(\\w+)}}");

    private final JavaMailSender mailSender;
    private final SpringTemplateEngine templateEngine;
    private final FileStorageConfig fileStorageConfig;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Sends an email using a template from the static folder.
     *
     * @param toEmail      Recipient email address
     * @param templatePath Folder name containing subject.txt and content.html
     * @param templateData Map of placeholder names to values (e.g., {"name": "John", "otp": "123456"})
     * @return true if sent successfully, false otherwise
     */
    public boolean send(String toEmail, String templatePath, Map<String, Object> templateData) {
        try {
            // Load template files
            String subject = loadTemplateFile(templatePath, "subject.txt");
            String body = loadTemplateFile(templatePath, "content.html");

            // Replace placeholders
            subject = replacePlaceholders(subject, templateData);
            body = replacePlaceholders(body, templateData);

            // Send email
            return sendEmail(toEmail, subject, body);

        } catch (IOException e) {
            log.error("Failed to load email template '{}': {}", templatePath, e.getMessage(), e);
            return false;
        } catch (Exception e) {
            log.error("Failed to send email to '{}': {}", toEmail, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Sends an email with raw subject and body (no template).
     *
     * @param toEmail Recipient email address
     * @param subject Email subject
     * @param body    Email body (HTML)
     * @return true if sent successfully, false otherwise
     */
    public boolean sendRaw(String toEmail, String subject, String body) {
        return sendEmail(toEmail, subject, body);
    }

    /**
     * Sends an email using Thymeleaf templates from the static folder.
     *
     * @param toEmail      Recipient email address
     * @param templatePath Folder name containing subject.txt and content.html (Thymeleaf templates)
     * @param context      Thymeleaf context with variables for template processing
     * @return true if sent successfully, false otherwise
     */
    public boolean sendWithThymeleaf(String toEmail, String templatePath, Context context) {
        try {
            // Load raw template files
            String subjectTemplate = loadTemplateFile(templatePath, "subject.txt");
            String bodyTemplate = loadTemplateFile(templatePath, "content.html");

            // Process with Thymeleaf
            String subject = templateEngine.process(subjectTemplate, context);
            String body = templateEngine.process(bodyTemplate, context);

            // Send email
            return sendEmail(toEmail, subject, body);

        } catch (IOException e) {
            log.error("Failed to load email template '{}': {}", templatePath, e.getMessage(), e);
            return false;
        } catch (Exception e) {
            log.error("Failed to send email to '{}': {}", toEmail, e.getMessage(), e);
            return false;
        }
    }

    // =====================================================
    // Private Helper Methods
    // =====================================================

    private String loadTemplateFile(String templatePath, String fileName) throws IOException {
        String fullPath = fileStorageConfig.getStaticDirPath(TEMPLATE_SUB_PATH + "/" + templatePath + "/" + fileName);
        Path filePath = Paths.get(fullPath);

        if (!Files.exists(filePath)) {
            throw new IOException("Template file not found: " + fullPath);
        }

        return Files.readString(filePath, StandardCharsets.UTF_8);
    }

    private String replacePlaceholders(String template, Map<String, Object> data) {
        if (template == null || data == null) {
            return template;
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String placeholder = matcher.group(1);
            Object value = data.get(placeholder);
            String replacement = value != null ? Matcher.quoteReplacement(value.toString()) : "";
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private boolean sendEmail(String toEmail, String subject, String body) {
        try {
            log.debug("Sending email to: {}", toEmail);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body, true); // true = HTML

            mailSender.send(message);

            log.info("Email sent successfully to: {}", toEmail);
            return true;

        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage(), e);
            return false;
        }
    }
}
