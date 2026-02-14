package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for appointment rescheduled notifications.
 * Contains both current appointment info and previous slot/doctor details.
 */
public record ApptRescheduledNotificationDto(
    // Current appointment details
    Long apptId,
    LocalDateTime startsAt,
    LocalDateTime endsAt,
    LocalDateTime holdExpiresAt,
    Boolean isFreeAppointment,
    BigDecimal totalAmount,
    ConsultationMode consultationMode,

    // Facility info
    Long facilityId,
    String facilityName,
    String facilityPhone,
    String facilityEmail,

    // Branch info
    Long branchId,
    String branchName,
    String branchAddress,
    String branchPhone,

    // Current (new) doctor info
    Long doctorId,
    String doctorName,
    String doctorEmail,

    // Patient info
    String patientId,
    String patientName,
    UserContactInfo patientContactInfo,

    // Payment info
    Long paymentId,

    // Reschedule-specific fields
    LocalDateTime oldStartsAt,
    LocalDateTime oldEndsAt,
    String oldDoctorName,
    String oldDoctorEmail,
    String rescheduleReason
) {}
