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
    private String patientId;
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
    private boolean hasPayment;
    private String totalAmount;

    // Branch Info
    private Long branchId;
    private String branchName;
    private String branchAddress;

    // Consultation Mode
    private String consultationMode;
    private boolean isOnline;

    // Hold Expiry (for payment pending)
    private String holdExpiresAtFormatted;
    private String holdExpiryNote;
}
