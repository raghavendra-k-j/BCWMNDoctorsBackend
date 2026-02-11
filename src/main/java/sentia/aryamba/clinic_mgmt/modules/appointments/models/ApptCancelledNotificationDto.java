package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for appointment cancelled notifications.
 * Contains appointment details with cancellation information.
 */
public record ApptCancelledNotificationDto(
    // Appointment details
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

    // Doctor info
    Long doctorId,
    String doctorName,
    String doctorEmail,

    // Patient info
    String patientId,
    String patientName,
    UserContactInfo patientContactInfo,

    // Payment info
    Long paymentId,

    // Cancellation-specific fields
    String cancellationReason
) {}
