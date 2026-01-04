package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Context data for rendering appointment email notifications.
 * Contains all placeholder values used in email templates.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApptNotificationContext {

    // Appointment Info
    private Long apptId;
    private LocalDate appointmentDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String appointmentType;
    private String appointmentStatus;

    // Patient Info
    private Long patientId;
    private String patientName;
    private String patientEmail;

    // Doctor Info
    private Long doctorId;
    private String doctorName;
    private String doctorEmail;

    // Facility Info
    private Long facilityId;
    private String facilityName;

    // Links
    private String appointmentLink;
    private String paymentLink;
    private String meetingLink;
    private String bookNewLink;
    private String scheduleLink;

    // Reschedule Info
    private LocalDate oldAppointmentDate;
    private LocalTime oldStartTime;

    // Cancellation Info
    private String cancellationReason;

    // Refund Info
    private boolean refundApplicable;
    private BigDecimal refundAmount;

    // Payment Info
    /** Flag indicating if appointment requires payment (amount > 0) */
    private boolean hasPayment;
}
