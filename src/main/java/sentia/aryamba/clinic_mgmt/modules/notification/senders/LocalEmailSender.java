package sentia.aryamba.clinic_mgmt.modules.notification.senders;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.modules.notification.templateengine.NotificationContextBuilder;

/**
 * Local implementation of EmailSender that uses Spring's JavaMailSender.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LocalEmailSender implements EmailSender {

    private static final String TEMPLATE_SUB_PATH = "email-templates";

    private final SpringTemplateEngine templateEngine;
    private final NotificationContextBuilder contextBuilder;

    @Value("${spring.mail.host:smtp.gmail.com}")
    private String defaultHost;

    @Value("${spring.mail.port:587}")
    private Integer defaultPort;

    @Value("${spring.mail.username}")
    private String defaultUsername;

    @Value("${spring.mail.password}")
    private String defaultPassword;

    @Value("${spring.mail.properties.mail.smtp.auth:true}")
    private String smtpAuth;

    @Value("${spring.mail.properties.mail.smtp.starttls.enable:true}")
    private String starttlsEnable;

    @Value("${spring.mail.from-name:}")
    private String defaultFromName;

    /**
     * Sends an email using the provided configuration and parameters.
     * Code Review: COMPLETED
     */
    @Override
    public EmailSenderRes sendEmail(EmailConfig config, String to, String subject, String body) {
        try {
            log.debug("Attempting to send email to: {}", to);
            JavaMailSender mailSender = createMailSender(config);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = getMimeMessageHelper(config, to, subject, message);
            helper.setText(body, true);
            mailSender.send(message);
            log.debug("Email sent successfully to: {}", to);
            return EmailSenderRes.success();
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
            return EmailSenderRes.failure();
        } catch (Exception e) {
            log.error("Unexpected error while sending email: {}", e.getMessage(), e);
            return EmailSenderRes.failure();
        }
    }

    /**
     * Sends an email using default configuration from application.properties.
     * Code Review: COMPLETED
     */
    @Override
    public EmailSenderRes sendEmail(String to, String subject, String body) {
        EmailConfig defaultConfig = getDefaultEmailConfig();
        return sendEmail(defaultConfig, to, subject, body);
    }


    /**
     * Sends an email using a template, loads subject and body templates, processes them with Thymeleaf.
     * Code Review: COMPLETED
     */
    @Override
    public EmailSenderRes sendEmailFromTemplate(EmailConfig config, String to, String templateId, Context context) {
        try {
            log.debug("Attempting to send email from template '{}' to: {}", templateId, to);

            // Load template files
            String subjectTemplate = loadTemplateFile(templateId, "subject.txt");
            String bodyTemplate = loadTemplateFile(templateId, "content.html");

            // Process with Thymeleaf
            String subject = templateEngine.process(subjectTemplate, context);
            String body = templateEngine.process(bodyTemplate, context);

            // Send email
            return sendEmail(config, to, subject, body);

        } catch (IOException e) {
            log.error("Failed to load email template '{}': {}", templateId, e.getMessage(), e);
            return EmailSenderRes.failure();
        } catch (Exception e) {
            log.error("Failed to send email to '{}' from template '{}': {}", to, templateId, e.getMessage(), e);
            return EmailSenderRes.failure();
        }
    }

    /**
     * Sends an email using a template with default configuration from application.properties.
     * Code Review: COMPLETED
     */
    @Override
    public EmailSenderRes sendEmailFromTemplate(String to, String templateId, Context context) {
        EmailConfig defaultConfig = getDefaultEmailConfig();
        return sendEmailFromTemplate(defaultConfig, to, templateId, context);
    }

    /**
     * Sends an email using a template, converts context object to Thymeleaf Context internally.
     * Code Review: COMPLETED
     */
    @Override
    public EmailSenderRes sendEmailFromTemplate(String to, String templateId, Object contextObject) {
        Context context = contextBuilder.buildEmailContext(contextObject);
        return sendEmailFromTemplate(to, templateId, context);
    }

    /**
     * Creates a MimeMessageHelper and sets the necessary email fields (from, to, subject).
     * Code Review: COMPLETED
     */
    private MimeMessageHelper getMimeMessageHelper(EmailConfig config, String to, String subject, MimeMessage message) throws MessagingException, UnsupportedEncodingException {
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        String fromEmail = config.getFromEmail() != null ? config.getFromEmail() : config.getUsername();
        if (config.getFromName() != null && !config.getFromName().isBlank()) {
            helper.setFrom(fromEmail, config.getFromName());
        } else {
            helper.setFrom(fromEmail);
        }
        helper.setTo(to);
        helper.setSubject(subject);
        return helper;
    }

    /**
     * Loads a template file from the classpath resources folder.
     * Code Review: COMPLETED
     */
    private String loadTemplateFile(String templateId, String fileName) throws IOException {
        String resourcePath = TEMPLATE_SUB_PATH + "/" + templateId + "/" + fileName;
        var resource = new ClassPathResource(resourcePath);
        if (!resource.exists()) {
            throw new IOException("Template file not found: " + resourcePath);
        }
        return resource.getContentAsString(StandardCharsets.UTF_8);
    }

    /**
     * Creates a JavaMailSenderImpl from the provided configuration.
     * Code Review: COMPLETED
     */
    private JavaMailSender createMailSender(EmailConfig config) {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(config.getHost());
        mailSender.setPort(config.getPort());
        mailSender.setUsername(config.getUsername());
        mailSender.setPassword(config.getPassword());
        String protocol = config.getProtocol();
        if (protocol == null || protocol.isBlank()) {
            protocol = "smtp";
        }
        mailSender.setProtocol(protocol);
        if (config.getProperties() != null) {
            mailSender.setJavaMailProperties(config.getProperties());
        }
        return mailSender;
    }

    /**
     * Gets default email configuration from application.properties.
     * Code Review: COMPLETED
     */
    private EmailConfig getDefaultEmailConfig() {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.smtp.ssl.trust", "*");

        return EmailConfig.builder()
                .host(defaultHost)
                .port(defaultPort)
                .username(defaultUsername)
                .password(defaultPassword)
                .fromEmail(defaultUsername)
                .fromName(defaultFromName)
                .protocol("smtp")
                .properties(props)
                .build();
    }

    
    @Override
    public EmailSenderRes sendEmail(String to, String subject, String body, List<EmailAttachment> attachments) {
        EmailConfig defaultConfig = getDefaultEmailConfig();
        return sendEmail(defaultConfig, to, subject, body, attachments);
    }

    @Override
    public EmailSenderRes sendEmail(EmailConfig config, String to, String subject, String body, List<EmailAttachment> attachments) {
        try {
            log.debug("Attempting to send email with {} attachment(s) to: {}", attachments != null ? attachments.size() : 0, to);
            JavaMailSender mailSender = createMailSender(config);
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = getMimeMessageHelper(config, to, subject, message);
            helper.setText(body, true);
            addAttachments(helper, attachments);
            mailSender.send(message);
            log.debug("Email with attachments sent successfully to: {}", to);
            return EmailSenderRes.success();
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
            return EmailSenderRes.failure();
        } catch (Exception e) {
            log.error("Unexpected error while sending email: {}", e.getMessage(), e);
            return EmailSenderRes.failure();
        }
    }

    @Override
    public EmailSenderRes sendEmailFromTemplate(String to, String templateId, Context context, List<EmailAttachment> attachments) {
        EmailConfig defaultConfig = getDefaultEmailConfig();
        return sendEmailFromTemplate(defaultConfig, to, templateId, context, attachments);
    }

    @Override
    public EmailSenderRes sendEmailFromTemplate(EmailConfig config, String to, String templateId, Context context, List<EmailAttachment> attachments) {
        try {
            log.debug("Attempting to send email from template '{}' with {} attachment(s) to: {}", templateId, attachments != null ? attachments.size() : 0, to);

            String subjectTemplate = loadTemplateFile(templateId, "subject.txt");
            String bodyTemplate = loadTemplateFile(templateId, "content.html");

            String subject = templateEngine.process(subjectTemplate, context);
            String body = templateEngine.process(bodyTemplate, context);

            return sendEmail(config, to, subject, body, attachments);

        } catch (IOException e) {
            log.error("Failed to load email template '{}': {}", templateId, e.getMessage(), e);
            return EmailSenderRes.failure();
        } catch (Exception e) {
            log.error("Failed to send email to '{}' from template '{}': {}", to, templateId, e.getMessage(), e);
            return EmailSenderRes.failure();
        }
    }

    /**
     * Adds attachments to the MimeMessageHelper.
     * Code Review: COMPLETED
     */
    private void addAttachments(MimeMessageHelper helper, List<EmailAttachment> attachments) throws MessagingException {
        if (attachments != null && !attachments.isEmpty()) {
            for (EmailAttachment attachment : attachments) {
                helper.addAttachment(attachment.getFilename(), attachment.getResource());
            }
        }
    }

}
