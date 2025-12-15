package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRescheduleEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptNotificationContext;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRescheduleRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptTypeRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailSenderReq;
import sentia.aryamba.clinic_mgmt.modules.messaging.email.EmailType;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

/**
 * Service for sending email notifications for appointment events.
 *
 * <h2>Features</h2>
 * <ul>
 *   <li>Sends emails to both patient and doctor</li>
 *   <li>Configurable per facility (can enable/disable)</li>
 *   <li>Asynchronous execution (non-blocking)</li>
 *   <li>Graceful error handling (failures are logged, not thrown)</li>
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
    private final ApptEmailTemplateService templateService;
    private final AppLinkService appLinkService;
    private final EmailSender emailSender;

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

            if (!apptConfigHelper.isEmailNotifyOnCreateEnabled(appt.getFacilityId())) {
                log.debug("Email notification on create disabled for facility {}", appt.getFacilityId());
                return;
            }

            Long facilityId = appt.getFacilityId();

            ApptNotificationContext ctx = buildContext(appt);
            ctx.setPaymentLink(buildPaymentLink(facilityId, apptId));

            // Send to patient
            sendToPatient(ctx, "Your Appointment Booking", templateService.renderCreatedPatientEmail(facilityId, ctx));

            // Send to doctor
            sendToDoctor(ctx, "New Appointment Scheduled", templateService.renderCreatedDoctorEmail(facilityId, ctx));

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

            if (!apptConfigHelper.isEmailNotifyOnConfirmEnabled(appt.getFacilityId())) {
                log.debug("Email notification on confirm disabled for facility {}", appt.getFacilityId());
                return;
            }

            Long facilityId = appt.getFacilityId();

            ApptNotificationContext ctx = buildContext(appt);
            ctx.setMeetingLink(buildMeetingLink(facilityId, apptId));

            // Send to patient
            sendToPatient(ctx, "Appointment Confirmed", templateService.renderConfirmedPatientEmail(facilityId, ctx));

            // Send to doctor
            sendToDoctor(ctx, "Appointment Confirmed", templateService.renderConfirmedDoctorEmail(facilityId, ctx));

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

            if (!apptConfigHelper.isEmailNotifyOnRescheduleEnabled(appt.getFacilityId())) {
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
            sendToPatient(ctx, "Appointment Rescheduled", templateService.renderRescheduledPatientEmail(facilityId, ctx));

            // Send to doctor
            sendToDoctor(ctx, "Appointment Rescheduled", templateService.renderRescheduledDoctorEmail(facilityId, ctx));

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

            if (!apptConfigHelper.isEmailNotifyOnCancelEnabled(appt.getFacilityId())) {
                log.debug("Email notification on cancel disabled for facility {}", appt.getFacilityId());
                return;
            }

            ApptNotificationContext ctx = buildContext(appt);
            ctx.setCancellationReason(appt.getCancellationReason());
            ctx.setBookNewLink(buildBookNewLink(appt.getFacilityId()));
            ctx.setScheduleLink(buildScheduleLink(appt.getFacilityId()));

            Long facilityId = appt.getFacilityId();

            // Send to patient
            sendToPatient(ctx, "Appointment Cancelled", templateService.renderCancelledPatientEmail(facilityId, ctx));

            // Send to doctor
            sendToDoctor(ctx, "Appointment Cancelled", templateService.renderCancelledDoctorEmail(facilityId, ctx));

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
            apptTypeRepo.findById(Math.toIntExact(appt.getApptTypeId())).ifPresent(apptType -> ctx.setAppointmentType(apptType.getName()));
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

    // #endregion

    // #region Email Sending

    /**
     * Sends email to patient if they have an email address.
     */
    private void sendToPatient(ApptNotificationContext ctx, String subject, String body) {
        if (ctx.getPatientEmail() == null || ctx.getPatientEmail().isBlank()) {
            log.debug("Patient {} has no email, skipping notification", ctx.getPatientId());
            return;
        }

        sendEmail(ctx.getPatientEmail(), subject, body);
    }

    /**
     * Sends email to doctor if they have an email address.
     */
    private void sendToDoctor(ApptNotificationContext ctx, String subject, String body) {
        if (ctx.getDoctorEmail() == null || ctx.getDoctorEmail().isBlank()) {
            log.debug("Doctor {} has no email, skipping notification", ctx.getDoctorId());
            return;
        }

        sendEmail(ctx.getDoctorEmail(), subject, body);
    }

    /**
     * Sends email using the email sender.
     */
    private void sendEmail(String to, String subject, String body) {
        try {
            EmailSenderReq req = EmailSenderReq.builder()
                    .to(to)
                    .subject(subject)
                    .body(body)
                    .type(EmailType.HTML)
                    .build();

            var result = emailSender.sendEmail(req);
            if (!result.isSuccess()) {
                log.warn("Email to {} failed: {}", to, result.getMessage());
            }
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }

    // #endregion

    // #region Link Building

    private String buildAppointmentLink(Long facilityId, Long apptId) {
        return appLinkService.getApptLinkBaseByFacilityId(facilityId) + "/" + apptId;
    }

    private String buildPaymentLink(Long facilityId, Long apptId) {
        // Fetch payment UID from DB
        ApptPaymentEntity payment = apptPaymentRepo.findFirstByApptId(apptId).orElse(null);
        if (payment != null && payment.getApptPaymentUid() != null) {
            return appLinkService.getApptPaymentLink(facilityId, payment.getApptPaymentUid());
        }
        // Fallback to appointment link if no payment found
        return buildAppointmentLink(facilityId, apptId);
    }

    private String buildMeetingLink(Long facilityId, Long apptId) {
        return appLinkService.getMeetingLinkBaseByFacilityId(facilityId) + "/" + apptId;
    }

    private String buildBookNewLink(Long facilityId) {
        return appLinkService.getBaseUrl(facilityId) + "/book-appointment";
    }

    private String buildScheduleLink(Long facilityId) {
        return appLinkService.getBaseUrl(facilityId) + "/doctor/schedule";
    }

    // #endregion
}
