package sentia.aryamba.clinic_mgmt.modules.session.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.config.StaticResourcesConfig;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;

/**
 * Service to handle sending onboarding emails for staff and patients.
 * 
 * <h2>Template Resolution</h2>
 * <ol>
 *   <li>Check database for facility-specific custom template via AuthConfigHelper</li>
 *   <li>If not found, load default template from file system</li>
 * </ol>
 * 
 * <h2>Template Location</h2>
 * <p>Default templates are loaded from the static/email-templates directory.</p>
 * 
 * <h2>Caching</h2>
 * <p>Default file templates are cached in memory after first load for performance.
 * Database templates are always fetched fresh to ensure latest version is used.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OnboardingEmailService {

    private final EmailSender emailSender;
    private final StaticResourcesConfig staticResourcesConfig;
    private final AuthConfigHelper authConfigHelper;

    private final Map<String, String> templateCache = new ConcurrentHashMap<>();

    // Default template file names
    private static final String DEFAULT_STAFF_TEMPLATE = "staff-created.html";
    private static final String DEFAULT_PATIENT_TEMPLATE = "patient-created.html";

    /**
     * Sends an onboarding email to a newly created staff member.
     *
     * @param facilityId Facility ID for template configuration
     * @param toEmail Recipient email address
     * @param context Map of placeholders for the template
     */
    public void sendStaffOnboardingEmail(Long facilityId, String toEmail, Map<String, Object> context) {
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("Cannot send staff onboarding email: Email is null or blank");
            return;
        }

        log.info("Sending staff onboarding email to: {}", toEmail);
        String template = getStaffTemplate(facilityId);
        String body = renderTemplate(template, context);

        EmailSenderReq request = EmailSenderReq.builder()
                .to(toEmail)
                .subject("Staff Account Created - " + context.getOrDefault("facility.name", "Clinic"))
                .body(body)
                .type(EmailType.HTML)
                .build();

        emailSender.sendEmail(request);
    }

    /**
     * Sends an onboarding email to a newly created patient.
     *
     * @param facilityId Facility ID for template configuration
     * @param toEmail Recipient email address
     * @param context Map of placeholders for the template
     */
    public void sendPatientOnboardingEmail(Long facilityId, String toEmail, Map<String, Object> context) {
        if (toEmail == null || toEmail.isBlank()) {
            log.warn("Cannot send patient onboarding email: Email is null or blank");
            return;
        }

        log.info("Sending patient onboarding email to: {}", toEmail);
        String template = getPatientTemplate(facilityId);
        String body = renderTemplate(template, context);

        EmailSenderReq request = EmailSenderReq.builder()
                .to(toEmail)
                .subject("Welcome - Complete Your Registration at " + context.getOrDefault("facility.name", "Clinic"))
                .body(body)
                .type(EmailType.HTML)
                .build();

        emailSender.sendEmail(request);
    }

    /**
     * Gets staff onboarding template with DB-first, file-fallback strategy.
     */
    private String getStaffTemplate(Long facilityId) {
        // Try database first
        String customTemplate = authConfigHelper.getStaffOnboardingEmailTemplate(facilityId);
        if (customTemplate != null && !customTemplate.isBlank()) {
            return customTemplate;
        }

        // Fall back to default file template
        return loadDefaultTemplate(DEFAULT_STAFF_TEMPLATE);
    }

    /**
     * Gets patient onboarding template with DB-first, file-fallback strategy.
     */
    private String getPatientTemplate(Long facilityId) {
        // Try database first
        String customTemplate = authConfigHelper.getPatientOnboardingEmailTemplate(facilityId);
        if (customTemplate != null && !customTemplate.isBlank()) {
            return customTemplate;
        }

        // Fall back to default file template
        return loadDefaultTemplate(DEFAULT_PATIENT_TEMPLATE);
    }

    /**
     * Loads a default template from file system with caching.
     */
    private String loadDefaultTemplate(String templateName) {
        return templateCache.computeIfAbsent(templateName, name -> {
            try {
                Path path = Paths.get(staticResourcesConfig.getEmailTemplatePath(name));
                if (Files.exists(path)) {
                    return Files.readString(path);
                } else {
                    log.error("Email template file does not exist: {}", path);
                    return getDefaultFallback();
                }
            } catch (IOException e) {
                log.error("Failed to load onboarding email template: {}", name, e);
                return getDefaultFallback();
            }
        });
    }

    /**
     * Renders an email template by replacing placeholders.
     */
    private String renderTemplate(String template, Map<String, Object> placeholders) {
        String result = template;
        for (Map.Entry<String, Object> entry : placeholders.entrySet()) {
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            result = result.replace("{{" + entry.getKey() + "}}", value);
        }
        return result;
    }

    private String getDefaultFallback() {
        return "<html><body><p>Welcome! Please use the link provided to complete your onboarding.</p></body></html>";
    }

    /**
     * Clears the template cache.
     */
    public void clearCache() {
        templateCache.clear();
    }
}
