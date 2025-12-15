package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCommonConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptNotificationContext;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for loading and rendering email templates for appointment notifications.
 *
 * <h2>Template Resolution</h2>
 * <ol>
 *   <li>Check database for facility-specific custom template</li>
 *   <li>If not found, load default template from file system</li>
 * </ol>
 *
 * <h2>Template Location</h2>
 * <p>Default templates are loaded from the static/email-templates directory.</p>
 *
 * <h2>Caching</h2>
 * <p>Default file templates are cached in memory after first load for performance.
 * Database templates are always fetched fresh to ensure latest version is used.</p>
 *
 * <h2>Placeholder Format</h2>
 * <p>Uses {{placeholderName}} syntax which is replaced with actual values.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptEmailTemplateService {

    private final ConfigService configService;

    @Value("${app.templates.email-dir:static/email-templates}")
    private String templateDir;

    private final Map<String, String> defaultTemplateCache = new ConcurrentHashMap<>();

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

    // Default template file names
    public static final String DEFAULT_TEMPLATE_CREATED_PATIENT = "appt_created_patient.html";
    public static final String DEFAULT_TEMPLATE_CREATED_DOCTOR = "appt_created_doctor.html";
    public static final String DEFAULT_TEMPLATE_CONFIRMED_PATIENT = "appt_confirmed_patient.html";
    public static final String DEFAULT_TEMPLATE_CONFIRMED_DOCTOR = "appt_confirmed_doctor.html";
    public static final String DEFAULT_TEMPLATE_RESCHEDULED_PATIENT = "appt_rescheduled_patient.html";
    public static final String DEFAULT_TEMPLATE_RESCHEDULED_DOCTOR = "appt_rescheduled_doctor.html";
    public static final String DEFAULT_TEMPLATE_CANCELLED_PATIENT = "appt_cancelled_patient.html";
    public static final String DEFAULT_TEMPLATE_CANCELLED_DOCTOR = "appt_cancelled_doctor.html";

    // #region Render Methods

    /**
     * Renders email for patient when appointment is created.
     */
    public String renderCreatedPatientEmail(Long facilityId, ApptNotificationContext ctx) {
        String template = getTemplate(facilityId, ApptCommonConst.KEY_EMAIL_TEMPLATE_CREATED_PATIENT, DEFAULT_TEMPLATE_CREATED_PATIENT);
        return replacePlaceholders(template, ctx);
    }

    /**
     * Renders email for doctor when appointment is created.
     */
    public String renderCreatedDoctorEmail(Long facilityId, ApptNotificationContext ctx) {
        String template = getTemplate(facilityId, ApptCommonConst.KEY_EMAIL_TEMPLATE_CREATED_DOCTOR, DEFAULT_TEMPLATE_CREATED_DOCTOR);
        return replacePlaceholders(template, ctx);
    }

    /**
     * Renders email for patient when appointment is confirmed.
     */
    public String renderConfirmedPatientEmail(Long facilityId, ApptNotificationContext ctx) {
        String template = getTemplate(facilityId, ApptCommonConst.KEY_EMAIL_TEMPLATE_CONFIRMED_PATIENT, DEFAULT_TEMPLATE_CONFIRMED_PATIENT);
        return replacePlaceholders(template, ctx);
    }

    /**
     * Renders email for doctor when appointment is confirmed.
     */
    public String renderConfirmedDoctorEmail(Long facilityId, ApptNotificationContext ctx) {
        String template = getTemplate(facilityId, ApptCommonConst.KEY_EMAIL_TEMPLATE_CONFIRMED_DOCTOR, DEFAULT_TEMPLATE_CONFIRMED_DOCTOR);
        return replacePlaceholders(template, ctx);
    }

    /**
     * Renders email for patient when appointment is rescheduled.
     */
    public String renderRescheduledPatientEmail(Long facilityId, ApptNotificationContext ctx) {
        String template = getTemplate(facilityId, ApptCommonConst.KEY_EMAIL_TEMPLATE_RESCHEDULED_PATIENT, DEFAULT_TEMPLATE_RESCHEDULED_PATIENT);
        return replacePlaceholders(template, ctx);
    }

    /**
     * Renders email for doctor when appointment is rescheduled.
     */
    public String renderRescheduledDoctorEmail(Long facilityId, ApptNotificationContext ctx) {
        String template = getTemplate(facilityId, ApptCommonConst.KEY_EMAIL_TEMPLATE_RESCHEDULED_DOCTOR, DEFAULT_TEMPLATE_RESCHEDULED_DOCTOR);
        return replacePlaceholders(template, ctx);
    }

    /**
     * Renders email for patient when appointment is cancelled.
     */
    public String renderCancelledPatientEmail(Long facilityId, ApptNotificationContext ctx) {
        String template = getTemplate(facilityId, ApptCommonConst.KEY_EMAIL_TEMPLATE_CANCELLED_PATIENT, DEFAULT_TEMPLATE_CANCELLED_PATIENT);
        return replacePlaceholders(template, ctx);
    }

    /**
     * Renders email for doctor when appointment is cancelled.
     */
    public String renderCancelledDoctorEmail(Long facilityId, ApptNotificationContext ctx) {
        String template = getTemplate(facilityId, ApptCommonConst.KEY_EMAIL_TEMPLATE_CANCELLED_DOCTOR, DEFAULT_TEMPLATE_CANCELLED_DOCTOR);
        return replacePlaceholders(template, ctx);
    }

    // #endregion

    // #region Template Loading

    /**
     * Gets template with DB-first, file-fallback strategy.
     *
     * @param facilityId       Facility ID for DB lookup
     * @param configKey        Config key for DB template
     * @param defaultFileName  Fallback file name
     * @return Template HTML content
     */
    private String getTemplate(Long facilityId, String configKey, String defaultFileName) {
        // Try database first
        Optional<String> dbTemplate = configService.getStringValue(facilityId, configKey);
        if (dbTemplate.isPresent() && !dbTemplate.get().isBlank()) {
            return dbTemplate.get();
        }

        // Fall back to default file template
        return loadDefaultTemplate(defaultFileName);
    }

    /**
     * Loads a default template from file system with caching.
     */
    private String loadDefaultTemplate(String templateName) {
        return defaultTemplateCache.computeIfAbsent(templateName, name -> {
            try {
                Path path = Paths.get(templateDir, name);
                return Files.readString(path);
            } catch (IOException e) {
                log.error("Failed to load email template: {}", name, e);
                return getFallbackTemplate();
            }
        });
    }

    // #endregion

    // #region Placeholder Replacement

    /**
     * Replaces all placeholders in template with values from context.
     */
    private String replacePlaceholders(String template, ApptNotificationContext ctx) {
        String result = template;

        // Patient info
        result = result.replace("{{patientName}}", safe(ctx.getPatientName()));

        // Doctor info
        result = result.replace("{{doctorName}}", safe(ctx.getDoctorName()));

        // Appointment date and time
        result = result.replace("{{appointmentDate}}", formatDate(ctx.getAppointmentDate()));
        result = result.replace("{{startTime}}", formatTime(ctx.getStartTime()));
        result = result.replace("{{endTime}}", formatTime(ctx.getEndTime()));
        result = result.replace("{{appointmentType}}", safe(ctx.getAppointmentType()));

        // Old appointment (for reschedule)
        result = result.replace("{{oldAppointmentDate}}", formatDate(ctx.getOldAppointmentDate()));
        result = result.replace("{{oldStartTime}}", formatTime(ctx.getOldStartTime()));

        // Links
        result = result.replace("{{appointmentLink}}", safe(ctx.getAppointmentLink()));
        result = result.replace("{{paymentLink}}", safe(ctx.getPaymentLink()));
        result = result.replace("{{meetingLink}}", safe(ctx.getMeetingLink()));
        result = result.replace("{{bookNewLink}}", safe(ctx.getBookNewLink()));
        result = result.replace("{{scheduleLink}}", safe(ctx.getScheduleLink()));

        // Cancellation
        result = result.replace("{{cancellationReason}}", safe(ctx.getCancellationReason()));

        // Refund
        result = result.replace("{{refundAmount}}", ctx.getRefundAmount() != null ? "₹" + ctx.getRefundAmount().toString() : "");

        // Facility
        result = result.replace("{{facilityName}}", safe(ctx.getFacilityName()));

        // Handle conditional blocks (simple implementation)
        if (ctx.isRefundApplicable()) {
            result = result.replace("{{#if refundApplicable}}", "");
            result = result.replace("{{/if}}", "");
        } else {
            // Remove the refund block entirely
            result = result.replaceAll("\\{\\{#if refundApplicable\\}\\}[\\s\\S]*?\\{\\{/if\\}\\}", "");
        }

        return result;
    }

    private String safe(String value) {
        return value != null ? value : "";
    }

    private String formatDate(java.time.LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }

    private String formatTime(java.time.LocalTime time) {
        return time != null ? time.format(TIME_FORMATTER) : "";
    }

    private String getFallbackTemplate() {
        return """
            <html>
            <body>
                <p>Appointment notification</p>
                <p>Please contact support for details.</p>
            </body>
            </html>
            """;
    }

    // #endregion

    /**
     * Clears the default template cache (for development/testing).
     */
    public void clearCache() {
        defaultTemplateCache.clear();
    }
}
