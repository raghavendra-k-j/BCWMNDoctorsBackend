package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateMissingException;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRescheduleEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptNotificationContext;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRescheduleRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptTypeRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.Channel;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateEntity;
import sentia.aryamba.clinic_mgmt.modules.messaging.templates.MessagingTemplateService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * Service for sending email notifications for appointment events.
 *
 * <h2>Features</h2>
 * <ul>
 *   <li>Sends emails to both patient and doctor</li>
 *   <li>Configurable per facility (can enable/disable)</li>
 *   <li>Asynchronous execution (non-blocking)</li>
 *   <li>Graceful error handling (failures are logged, not thrown)</li>
 *   <li>Uses Thymeleaf templates from MessagingTemplateService</li>
 * </ul>
 *
 * <h2>Events Supported</h2>
 * <ul>
 *   <li>Created - Appointment booked, pending payment</li>
 *   <li>Confirmed - Payment received</li>
 *   <li>Rescheduled - Time changed</li>
 *   <li>Cancelled - Appointment cancelled</li>
 * </ul>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptNotificationService {

    private final ApptRepo apptRepo;
    private final ApptRescheduleRepo apptRescheduleRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptTypeRepo apptTypeRepo;
    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final FacilityRepo facilityRepo;
    private final ApptConfigHelper apptConfigHelper;
    private final AppLinkService appLinkService;
    private final EmailSender emailSender;
    private final MessagingTemplateService templateService;
    private final SpringTemplateEngine templateEngine;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

    // #region Created Notification

    /**
     * Sends notification when appointment is created (pending payment).
     */
    @Async
    public void sendCreatedNotification(Long apptId) {
        try {
            ApptEntity appt = apptRepo.findById(apptId).orElse(null);
            if (appt == null) {
                log.warn("Cannot send created notification: appointment {} not found", apptId);
                return;
            }

            if (!apptConfigHelper.getCreateNotificationChannels(appt.getFacilityId()).contains(Channel.EMAIL)) {
                log.debug("Email notification on create disabled for facility {}", appt.getFacilityId());
                return;
            }

            Long facilityId = appt.getFacilityId();

            ApptNotificationContext ctx = buildContext(appt);
            
            // Determine if payment is required (amount > 0)
            boolean hasPayment = determineHasPayment(apptId);
            ctx.setHasPayment(hasPayment);
            if (hasPayment) {
                ctx.setPaymentLink(buildPaymentLink(facilityId, apptId));
            }

            // Send to patient
            sendEmail(
                ctx.getPatientEmail(),
                facilityId,
                MessageTemplateKeys.EMAIL_APPT_CREATED_PATIENT,
                ctx,
                "patient"
            );

            // Send to doctor
            sendEmail(
                ctx.getDoctorEmail(),
                facilityId,
                MessageTemplateKeys.EMAIL_APPT_CREATED_DOCTOR,
                ctx,
                "doctor"
            );

        } catch (Exception e) {
            log.error("Failed to send created notification for apptId: {}", apptId, e);
        }
    }

    // #endregion

    // #region Confirmed Notification

    /**
     * Sends notification when appointment is confirmed (payment received).
     */
    @Async
    public void sendConfirmedNotification(Long apptId) {
        try {
            ApptEntity appt = apptRepo.findById(apptId).orElse(null);
            if (appt == null) {
                log.warn("Cannot send confirmed notification: appointment {} not found", apptId);
                return;
            }

            if (!apptConfigHelper.getConfirmNotificationChannels(appt.getFacilityId()).contains(Channel.EMAIL)) {
                log.debug("Email notification on confirm disabled for facility {}", appt.getFacilityId());
                return;
            }

            Long facilityId = appt.getFacilityId();

            ApptNotificationContext ctx = buildContext(appt);
            ctx.setMeetingLink(buildMeetingLink(facilityId, apptId));

            // Send to patient
            sendEmail(
                ctx.getPatientEmail(),
                facilityId,
                MessageTemplateKeys.EMAIL_APPT_CONFIRMED_PATIENT,
                ctx,
                "patient"
            );

            // Send to doctor
            sendEmail(
                ctx.getDoctorEmail(),
                facilityId,
                MessageTemplateKeys.EMAIL_APPT_CONFIRMED_DOCTOR,
                ctx,
                "doctor"
            );

        } catch (Exception e) {
            log.error("Failed to send confirmed notification for apptId: {}", apptId, e);
        }
    }

    // #endregion

    // #region Rescheduled Notification

    /**
     * Sends notification when appointment is rescheduled.
     * Fetches old schedule from reschedule history.
     */
    @Async
    public void sendRescheduledNotification(Long apptId) {
        try {
            ApptEntity appt = apptRepo.findById(apptId).orElse(null);
            if (appt == null) {
                log.warn("Cannot send rescheduled notification: appointment {} not found", apptId);
                return;
            }

            if (!apptConfigHelper.getRescheduleNotificationChannels(appt.getFacilityId()).contains(Channel.EMAIL)) {
                log.debug("Email notification on reschedule disabled for facility {}", appt.getFacilityId());
                return;
            }

            // Fetch old schedule from reschedule history (most recent)
            var rescheduleHistory = apptRescheduleRepo.findByApptIdOrderByRescheduledAtDesc(apptId);
            ApptNotificationContext ctx = buildContext(appt);

            if (!rescheduleHistory.isEmpty()) {
                ApptRescheduleEntity latest = rescheduleHistory.get(0);
                if (latest.getPrevStartsAt() != null) {
                    ctx.setOldAppointmentDate(latest.getPrevStartsAt().toLocalDate());
                    ctx.setOldStartTime(latest.getPrevStartsAt().toLocalTime());
                }
            }

            Long facilityId = appt.getFacilityId();

            // Send to patient
            sendEmail(
                ctx.getPatientEmail(),
                facilityId,
                MessageTemplateKeys.EMAIL_APPT_RESCHEDULED_PATIENT,
                ctx,
                "patient"
            );

            // Send to doctor
            sendEmail(
                ctx.getDoctorEmail(),
                facilityId,
                MessageTemplateKeys.EMAIL_APPT_RESCHEDULED_DOCTOR,
                ctx,
                "doctor"
            );

        } catch (Exception e) {
            log.error("Failed to send rescheduled notification for apptId: {}", apptId, e);
        }
    }

    // #endregion

    // #region Cancelled Notification

    /**
     * Sends notification when appointment is cancelled.
     */
    @Async
    public void sendCancelledNotification(Long apptId) {
        try {
            ApptEntity appt = apptRepo.findById(apptId).orElse(null);
            if (appt == null) {
                log.warn("Cannot send cancelled notification: appointment {} not found", apptId);
                return;
            }

            if (!apptConfigHelper.getCancelNotificationChannels(appt.getFacilityId()).contains(Channel.EMAIL)) {
                log.debug("Email notification on cancel disabled for facility {}", appt.getFacilityId());
                return;
            }

            ApptNotificationContext ctx = buildContext(appt);
            ctx.setCancellationReason(appt.getCancellationReason());
            ctx.setBookNewLink(buildBookNewLink(appt.getFacilityId()));
            ctx.setScheduleLink(buildScheduleLink(appt.getFacilityId()));

            Long facilityId = appt.getFacilityId();

            // Send to patient
            sendEmail(
                ctx.getPatientEmail(),
                facilityId,
                MessageTemplateKeys.EMAIL_APPT_CANCELLED_PATIENT,
                ctx,
                "patient"
            );

            // Send to doctor
            sendEmail(
                ctx.getDoctorEmail(),
                facilityId,
                MessageTemplateKeys.EMAIL_APPT_CANCELLED_DOCTOR,
                ctx,
                "doctor"
            );

        } catch (Exception e) {
            log.error("Failed to send cancelled notification for apptId: {}", apptId, e);
        }
    }

    // #endregion

    // #region Context Building

    /**
     * Builds notification context from appointment entity.
     */
    private ApptNotificationContext buildContext(ApptEntity appt) {
        ApptNotificationContext ctx = new ApptNotificationContext();

        // Appointment info
        ctx.setApptId(appt.getApptId());
        ctx.setAppointmentDate(appt.getApptDate());
        ctx.setStartTime(appt.getStartsAt() != null ? appt.getStartsAt().toLocalTime() : null);
        ctx.setEndTime(appt.getEndsAt() != null ? appt.getEndsAt().toLocalTime() : null);
        ctx.setAppointmentStatus(appt.getStatus() != null ? appt.getStatus().getValue() : null);
        ctx.setAppointmentLink(buildAppointmentLink(appt.getFacilityId(), appt.getApptId()));

        // Fetch appointment type name from DB
        if (appt.getApptTypeId() != null) {
            apptTypeRepo.findById(appt.getApptTypeId()).ifPresent(apptType -> ctx.setAppointmentType(apptType.getName()));
        }

        // Patient info
        ctx.setPatientId(appt.getPatientId());
        PatientEntity patient = patientRepo.findById(appt.getPatientId()).orElse(null);
        if (patient != null) {
            ctx.setPatientName(patient.getName());
            ctx.setPatientEmail(patient.getEmail());
        }

        // Doctor info - fetch name and email from StaffEntity
        ctx.setDoctorId(appt.getDoctorId());
        if (appt.getDoctorId() != null) {
            DoctorEntity doctor = doctorRepo.findById(appt.getDoctorId()).orElse(null);
            if (doctor != null && doctor.getStaffId() != null) {
                StaffEntity staff = staffRepo.findById(doctor.getStaffId()).orElse(null);
                if (staff != null) {
                    // Build doctor name from first + last name
                    String doctorName = staff.getFirstName();
                    if (staff.getLastName() != null && !staff.getLastName().isBlank()) {
                        doctorName += " " + staff.getLastName();
                    }
                    ctx.setDoctorName(doctorName);
                    ctx.setDoctorEmail(staff.getEmail());
                }
            }
        }

        // Facility info
        ctx.setFacilityId(appt.getFacilityId());
        FacilityEntity facility = facilityRepo.findById(appt.getFacilityId()).orElse(null);
        if (facility != null) {
            ctx.setFacilityName(facility.getName());
        }

        return ctx;
    }

    /**
     * Builds Thymeleaf context from notification context.
     * Formats dates and times for display.
     */
    private Context buildThymeleafContext(ApptNotificationContext ctx) {
        Context context = new Context();

        // Patient info
        context.setVariable("patientName", safe(ctx.getPatientName()));

        // Doctor info
        context.setVariable("doctorName", safe(ctx.getDoctorName()));

        // Appointment date and time (formatted for display)
        context.setVariable("appointmentDate", formatDate(ctx.getAppointmentDate()));
        context.setVariable("startTime", formatTime(ctx.getStartTime()));
        context.setVariable("endTime", formatTime(ctx.getEndTime()));
        context.setVariable("appointmentType", safe(ctx.getAppointmentType()));

        // Old appointment (for reschedule)
        context.setVariable("oldAppointmentDate", formatDate(ctx.getOldAppointmentDate()));
        context.setVariable("oldStartTime", formatTime(ctx.getOldStartTime()));

        // Links
        context.setVariable("appointmentLink", safe(ctx.getAppointmentLink()));
        context.setVariable("paymentLink", safe(ctx.getPaymentLink()));
        context.setVariable("meetingLink", safe(ctx.getMeetingLink()));
        context.setVariable("bookNewLink", safe(ctx.getBookNewLink()));
        context.setVariable("scheduleLink", safe(ctx.getScheduleLink()));

        // Cancellation
        context.setVariable("cancellationReason", safe(ctx.getCancellationReason()));

        // Refund
        context.setVariable("refundApplicable", ctx.isRefundApplicable());
        context.setVariable("refundAmount", ctx.getRefundAmount());

        // Payment flag
        context.setVariable("hasPayment", ctx.isHasPayment());

        // Facility
        context.setVariable("facilityName", safe(ctx.getFacilityName()));

        return context;
    }

    // #endregion

    // #region Email Sending

    /**
     * Sends email using Thymeleaf template from MessagingTemplateService.
     *
     * @param to          Recipient email address
     * @param facilityId  Facility ID for template lookup
     * @param templateKey Template key from MessageTemplateKeys
     * @param ctx         Notification context
     * @param recipient   Recipient type for logging (patient/doctor)
     */
    private void sendEmail(String to, Long facilityId, String templateKey, ApptNotificationContext ctx, String recipient) {
        if (to == null || to.isBlank()) {
            log.debug("No email address for {}, skipping notification", recipient);
            return;
        }

        try {
            // Load template
            MessagingTemplateEntity template = templateService.templateByKey(facilityId, templateKey);
            if (template == null) {
                log.error("Template not found: {} for facility {}", templateKey, facilityId);
                throw new MessagingTemplateMissingException(templateKey, facilityId);
            }

            // Build Thymeleaf context
            Context thymeleafContext = buildThymeleafContext(ctx);

            // Process template with Thymeleaf
            String subject = templateEngine.process(template.getSubject(), thymeleafContext);
            String content = templateEngine.process(template.getContent(), thymeleafContext);

            if (subject == null || subject.isBlank()) {
                log.error("Subject is missing or empty for template: {}", templateKey);
                return;
            }

            if (content == null || content.isBlank()) {
                log.error("Content is missing or empty for template: {}", templateKey);
                return;
            }

            // Send Email
            EmailSenderReq req = new EmailSenderReq();
            req.setTo(to);
            req.setSubject(subject);
            req.setBody(content);
            req.setType(EmailType.HTML);

            var result = emailSender.sendEmail(req);
            if (!result.isSuccess()) {
                log.warn("Email to {} failed: EmailSender reports failure", to);
            } else {
                log.debug("Email sent successfully to {} using template {}", to, templateKey);
            }

        } catch (MessagingTemplateMissingException e) {
            log.error("Template missing: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    // #endregion

    // #region Helper Methods

    /**
     * Determines if the appointment requires payment (amount > 0).
     */
    private boolean determineHasPayment(Long apptId) {
        ApptPaymentEntity payment = apptPaymentRepo.findFirstByApptId(apptId).orElse(null);
        return payment != null 
               && payment.getTotalAmount() != null 
               && payment.getTotalAmount().compareTo(BigDecimal.ZERO) > 0;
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

    // #endregion

    // #region Link Building

    private String buildAppointmentLink(Long facilityId, Long apptId) {
        return appLinkService.getAppointmentUrl(facilityId) + "/" + apptId;
    }

    private String buildPaymentLink(Long facilityId, Long apptId) {
        // Fetch payment UID from DB
        ApptPaymentEntity payment = apptPaymentRepo.findFirstByApptId(apptId).orElse(null);
        if (payment != null && payment.getApptPaymentUid() != null) {
            return appLinkService.getAppointmentPaymentUrl(facilityId, String.valueOf(payment.getApptId()));
        }
        // Fallback to appointment link if no payment found
        return buildAppointmentLink(facilityId, apptId);
    }

    private String buildMeetingLink(Long facilityId, Long apptId) {
        return appLinkService.getAppointmentMeetingUrl(facilityId) + "/" + apptId;
    }

    private String buildBookNewLink(Long facilityId) {
        return appLinkService.getBaseUrl(facilityId) + "/book-appointment";
    }

    private String buildScheduleLink(Long facilityId) {
        return appLinkService.getBaseUrl(facilityId) + "/doctor/schedule";
    }

    // #endregion
}
