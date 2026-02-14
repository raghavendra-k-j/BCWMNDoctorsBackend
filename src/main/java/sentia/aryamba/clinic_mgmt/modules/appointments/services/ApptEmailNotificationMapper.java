package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCancelledNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCompletedNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRescheduledNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Mapper for building Thymeleaf contexts for appointment email notifications.
 * Handles template selection and variable mapping for patient and doctor emails.
 */
@Component
@RequiredArgsConstructor
public class ApptEmailNotificationMapper {

    private final AppLinkService appLinkService;
    private final AppAmtUtils appAmtUtils;
    private final DateTimeUtils dateTimeUtils;
    private final ApptHelper apptHelper;

    //#region Template Paths

    public static final String TEMPLATE_APPT_CREATED_PATIENT = "appointment-created-patient";
    public static final String TEMPLATE_APPT_CREATED_DOCTOR = "appointment-created-doctor";
    public static final String TEMPLATE_APPT_CONFIRMED_FREE_PATIENT = "appointment-confirmed-free-patient";
    public static final String TEMPLATE_APPT_CONFIRMED_FREE_DOCTOR = "appointment-confirmed-free-doctor";
    public static final String TEMPLATE_APPT_CONFIRMED_PAID_PATIENT = "appointment-confirmed-paid-patient";
    public static final String TEMPLATE_APPT_CONFIRMED_PAID_DOCTOR = "appointment-confirmed-paid-doctor";
    public static final String TEMPLATE_APPT_RESCHEDULED_PATIENT = "appointment-rescheduled-patient";
    public static final String TEMPLATE_APPT_RESCHEDULED_NEW_DOCTOR = "appointment-rescheduled-new-doctor";
    public static final String TEMPLATE_APPT_RESCHEDULED_OLD_DOCTOR = "appointment-rescheduled-old-doctor";
    public static final String TEMPLATE_APPT_CANCELLED_PATIENT = "appointment-cancelled-patient";
    public static final String TEMPLATE_APPT_CANCELLED_DOCTOR = "appointment-cancelled-doctor";
    public static final String TEMPLATE_APPT_COMPLETED_PATIENT = "appointment-completed-patient";
    public static final String TEMPLATE_APPT_COMPLETED_DOCTOR = "appointment-completed-doctor";

    //#endregion

    //#region Template Selection

    /**
     * Determines the patient template path based on appointment status.
     */
    public String getPatientTemplatePath(ApptNotificationDto dto, ApptStatus status) {
        boolean isFreeAppt = Boolean.TRUE.equals(dto.isFreeAppointment());

        if (ApptStatus.CONFIRMED.equals(status)) {
            return isFreeAppt ? TEMPLATE_APPT_CONFIRMED_FREE_PATIENT : TEMPLATE_APPT_CONFIRMED_PAID_PATIENT;
        }
        return TEMPLATE_APPT_CREATED_PATIENT;
    }

    /**
     * Determines the doctor template path based on appointment status.
     */
    public String getDoctorTemplatePath(ApptNotificationDto dto, ApptStatus status) {
        boolean isFreeAppt = Boolean.TRUE.equals(dto.isFreeAppointment());

        if (ApptStatus.CONFIRMED.equals(status)) {
            return isFreeAppt ? TEMPLATE_APPT_CONFIRMED_FREE_DOCTOR : TEMPLATE_APPT_CONFIRMED_PAID_DOCTOR;
        }
        return TEMPLATE_APPT_CREATED_DOCTOR;
    }

    //#endregion

    //#region Context Builders

    /**
     * Builds Thymeleaf context for patient email.
     */
    public Context buildPatientContext(ApptNotificationDto dto, ApptStatus status) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());
        boolean isConfirmed = ApptStatus.CONFIRMED.equals(status);
        boolean isFreeAppt = Boolean.TRUE.equals(dto.isFreeAppointment());

        // Common variables
        context.setVariable("patientName", dto.patientName());
        context.setVariable("doctorName", dto.doctorName());
        context.setVariable("appointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("startTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("endTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");
        context.setVariable("consultationMode", isOnline ? "Online Consultation" : "In-Person Visit");
        context.setVariable("appointmentLink", appLinkService.getPatientApptUrl(dto.facilityId(), String.valueOf(dto.apptId())));
        context.setVariable("isOnline", isOnline);
        context.setVariable("facilityName", dto.facilityName());
        context.setVariable("facilityEmail", dto.facilityEmail());
        context.setVariable("facilityPhone", dto.facilityPhone());

        // Branch info (for offline consultations)
        context.setVariable("branchName", dto.branchName());
        context.setVariable("branchAddress", dto.branchAddress());

        // Payment-related variables
        if (dto.totalAmount() != null && dto.totalAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            context.setVariable("totalAmount", appAmtUtils.fmtAmountWithSymbol(dto.totalAmount()));
        }

        // For created/pending appointments
        if (!isConfirmed && !isFreeAppt) {
            context.setVariable("paymentLink", appLinkService.getApptPaymentUrl(dto.facilityId(), String.valueOf(dto.apptId())));
            if (dto.holdExpiresAt() != null) {
                context.setVariable("holdExpiryNote", apptHelper.formatHoldExpiryNote(dto.holdExpiresAt()));
            }
        }

        // For confirmed appointments with meeting link
        if (isConfirmed && isOnline) {
            context.setVariable("meetingLink", appLinkService.getAppointmentMeetingUrl(dto.facilityId()) + "/" + dto.apptId());
        }

        return context;
    }

    /**
     * Builds Thymeleaf context for doctor email.
     */
    public Context buildDoctorContext(ApptNotificationDto dto, ApptStatus status) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());
        boolean isConfirmed = ApptStatus.CONFIRMED.equals(status);
        boolean isFreeAppt = Boolean.TRUE.equals(dto.isFreeAppointment());

        // Common variables
        context.setVariable("doctorName", dto.doctorName());
        context.setVariable("patientName", dto.patientName());
        context.setVariable("appointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("startTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("endTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");
        context.setVariable("consultationMode", isOnline ? "Online Consultation" : "In-Person Visit");
        context.setVariable("appointmentLink", appLinkService.getStaffApptUrl(dto.facilityId(), String.valueOf(dto.apptId())));
        context.setVariable("isOnline", isOnline);
        context.setVariable("facilityName", dto.facilityName());

        // For confirmed appointments with payment
        if (isConfirmed && !isFreeAppt && dto.totalAmount() != null) {
            context.setVariable("totalAmount", appAmtUtils.fmtAmountWithSymbol(dto.totalAmount()));
        }

        // For confirmed appointments with meeting link
        if (isConfirmed && isOnline) {
            context.setVariable("meetingLink", appLinkService.getAppointmentMeetingUrl(dto.facilityId()) + "/" + dto.apptId());
        }

        return context;
    }

    //#endregion

    //#region Rescheduled Context Builders

    /**
     * Builds Thymeleaf context for patient rescheduled email.
     */
    public Context buildRescheduledPatientContext(ApptRescheduledNotificationDto dto) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());

        // Common variables (new appointment info)
        context.setVariable("patientName", dto.patientName());
        context.setVariable("doctorName", dto.doctorName());
        context.setVariable("appointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("startTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("endTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");
        context.setVariable("consultationMode", isOnline ? "Online Consultation" : "In-Person Visit");
        context.setVariable("appointmentLink", appLinkService.getPatientApptUrl(dto.facilityId(), String.valueOf(dto.apptId())));
        context.setVariable("isOnline", isOnline);
        context.setVariable("facilityName", dto.facilityName());
        context.setVariable("facilityEmail", dto.facilityEmail());
        context.setVariable("facilityPhone", dto.facilityPhone());

        // Branch info (for offline consultations)
        context.setVariable("branchName", dto.branchName());
        context.setVariable("branchAddress", dto.branchAddress());

        // New appointment details (for template compatibility)
        context.setVariable("newDoctorName", dto.doctorName());
        context.setVariable("newAppointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("newStartTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("newEndTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");

        // Old appointment details
        context.setVariable("oldDoctorName", dto.oldDoctorName());
        context.setVariable("oldAppointmentDate", formatAppointmentDate(dto.oldStartsAt()));
        context.setVariable("oldStartTime", dto.oldStartsAt() != null ? dateTimeUtils.fmtTime(dto.oldStartsAt()) : "");
        context.setVariable("oldEndTime", dto.oldEndsAt() != null ? dateTimeUtils.fmtTime(dto.oldEndsAt()) : "");
        context.setVariable("rescheduleReason", dto.rescheduleReason());

        // For online appointments with meeting link
        if (isOnline) {
            context.setVariable("meetingLink", appLinkService.getAppointmentMeetingUrl(dto.facilityId()) + "/" + dto.apptId());
        }

        return context;
    }

    /**
     * Builds Thymeleaf context for new doctor rescheduled email.
     */
    public Context buildRescheduledNewDoctorContext(ApptRescheduledNotificationDto dto) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());

        // Common variables (new appointment info)
        context.setVariable("doctorName", dto.doctorName());
        context.setVariable("patientName", dto.patientName());
        context.setVariable("appointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("startTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("endTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");
        context.setVariable("consultationMode", isOnline ? "Online Consultation" : "In-Person Visit");
        context.setVariable("appointmentLink", appLinkService.getStaffApptUrl(dto.facilityId(), String.valueOf(dto.apptId())));
        context.setVariable("isOnline", isOnline);
        context.setVariable("facilityName", dto.facilityName());

        // New appointment details (for template compatibility)
        context.setVariable("newDoctorName", dto.doctorName());
        context.setVariable("newAppointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("newStartTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("newEndTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");

        // Old appointment details
        context.setVariable("oldDoctorName", dto.oldDoctorName());
        context.setVariable("oldAppointmentDate", formatAppointmentDate(dto.oldStartsAt()));
        context.setVariable("oldStartTime", dto.oldStartsAt() != null ? dateTimeUtils.fmtTime(dto.oldStartsAt()) : "");
        context.setVariable("oldEndTime", dto.oldEndsAt() != null ? dateTimeUtils.fmtTime(dto.oldEndsAt()) : "");
        context.setVariable("rescheduleReason", dto.rescheduleReason());

        // For online appointments with meeting link
        if (isOnline) {
            context.setVariable("meetingLink", appLinkService.getAppointmentMeetingUrl(dto.facilityId()) + "/" + dto.apptId());
        }

        return context;
    }

    /**
     * Builds Thymeleaf context for old doctor notification (when patient transferred).
     */
    public Context buildRescheduledOldDoctorContext(ApptRescheduledNotificationDto dto) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());

        // Old doctor details
        context.setVariable("doctorName", dto.oldDoctorName());
        context.setVariable("patientName", dto.patientName());
        context.setVariable("patientId", dto.patientId());

        // Old appointment details
        context.setVariable("oldDoctorName", dto.oldDoctorName());
        context.setVariable("oldAppointmentDate", formatAppointmentDate(dto.oldStartsAt()));
        context.setVariable("oldStartTime", dto.oldStartsAt() != null ? dateTimeUtils.fmtTime(dto.oldStartsAt()) : "");
        context.setVariable("oldEndTime", dto.oldEndsAt() != null ? dateTimeUtils.fmtTime(dto.oldEndsAt()) : "");

        // New appointment details (where patient transferred)
        context.setVariable("newDoctorName", dto.doctorName());
        context.setVariable("newAppointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("newStartTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("newEndTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");

        context.setVariable("facilityName", dto.facilityName());
        context.setVariable("isOnline", isOnline);

        return context;
    }

    //#endregion

    //#region Cancelled Context Builders

    /**
     * Builds Thymeleaf context for patient cancelled email.
     */
    public Context buildCancelledPatientContext(ApptCancelledNotificationDto dto) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());

        // Common variables
        context.setVariable("patientName", dto.patientName());
        context.setVariable("doctorName", dto.doctorName());
        context.setVariable("appointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("startTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("endTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");
        context.setVariable("consultationMode", isOnline ? "Online Consultation" : "In-Person Visit");
        context.setVariable("isOnline", isOnline);
        context.setVariable("facilityName", dto.facilityName());
        context.setVariable("facilityEmail", dto.facilityEmail());
        context.setVariable("facilityPhone", dto.facilityPhone());

        // Branch info (for offline consultations)
        context.setVariable("branchName", dto.branchName());
        context.setVariable("branchAddress", dto.branchAddress());

        // Cancellation reason
        context.setVariable("cancellationReason", dto.cancellationReason());

        return context;
    }

    /**
     * Builds Thymeleaf context for doctor cancelled email.
     */
    public Context buildCancelledDoctorContext(ApptCancelledNotificationDto dto) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());

        // Common variables
        context.setVariable("doctorName", dto.doctorName());
        context.setVariable("patientName", dto.patientName());
        context.setVariable("appointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("startTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("endTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");
        context.setVariable("consultationMode", isOnline ? "Online Consultation" : "In-Person Visit");
        context.setVariable("isOnline", isOnline);
        context.setVariable("facilityName", dto.facilityName());

        // Branch info (for offline consultations)
        context.setVariable("branchName", dto.branchName());
        context.setVariable("branchAddress", dto.branchAddress());

        // Cancellation reason
        context.setVariable("cancellationReason", dto.cancellationReason());

        return context;
    }

    //#endregion

    //#region Completed Context Builders

    /**
     * Builds Thymeleaf context for patient completed email.
     */
    public Context buildCompletedPatientContext(ApptCompletedNotificationDto dto) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());

        // Common variables
        context.setVariable("patientName", dto.patientName());
        context.setVariable("doctorName", dto.doctorName());
        context.setVariable("appointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("startTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("endTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");
        context.setVariable("consultationMode", isOnline ? "Online Consultation" : "In-Person Visit");
        context.setVariable("isOnline", isOnline);
        context.setVariable("facilityName", dto.facilityName());
        context.setVariable("facilityEmail", dto.facilityEmail());
        context.setVariable("facilityPhone", dto.facilityPhone());

        // Branch info (for offline consultations)
        context.setVariable("branchName", dto.branchName());
        context.setVariable("branchAddress", dto.branchAddress());

        // For completed appointments with payment
        if (dto.totalAmount() != null && dto.totalAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            context.setVariable("totalAmount", appAmtUtils.fmtAmountWithSymbol(dto.totalAmount()));
        }

        return context;
    }

    /**
     * Builds Thymeleaf context for doctor completed email.
     */
    public Context buildCompletedDoctorContext(ApptCompletedNotificationDto dto) {
        Context context = new Context();
        boolean isOnline = ConsultationMode.ONLINE.equals(dto.consultationMode());

        // Common variables
        context.setVariable("doctorName", dto.doctorName());
        context.setVariable("patientName", dto.patientName());
        context.setVariable("appointmentDate", formatAppointmentDate(dto.startsAt()));
        context.setVariable("startTime", dto.startsAt() != null ? dateTimeUtils.fmtTime(dto.startsAt()) : "");
        context.setVariable("endTime", dto.endsAt() != null ? dateTimeUtils.fmtTime(dto.endsAt()) : "");
        context.setVariable("consultationMode", isOnline ? "Online Consultation" : "In-Person Visit");
        context.setVariable("isOnline", isOnline);
        context.setVariable("facilityName", dto.facilityName());

        // Branch info (for offline consultations)
        context.setVariable("branchName", dto.branchName());
        context.setVariable("branchAddress", dto.branchAddress());

        // For completed appointments with payment
        if (dto.totalAmount() != null && dto.totalAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
            context.setVariable("totalAmount", appAmtUtils.fmtAmountWithSymbol(dto.totalAmount()));
        }

        return context;
    }

    //#endregion

    //#region Helper Methods

    private String formatAppointmentDate(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        String dayOfWeek = dateTime.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String day = String.valueOf(dateTime.getDayOfMonth());
        String month = dateTime.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String year = String.valueOf(dateTime.getYear());
        return String.format("%s, %s %s %s", dayOfWeek, day, month, year);
    }

    //#endregion
}
