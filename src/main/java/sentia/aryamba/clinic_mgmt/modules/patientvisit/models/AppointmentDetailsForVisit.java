package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
public class AppointmentDetailsForVisit {

    private Long appointmentId;
    private String patientId;
    private LocalDate aptDate;
    private LocalDateTime startTime;
    private String consultationType;
    private ApptStatus status;
    private String reason;
    private BigDecimal amount;
    private ApptPaymentStatus paymentStatus;

    public AppointmentDetailsForVisit(
            Long appointmentId,
            String patientId,
            LocalDate aptDate,
            ApptStatus status,
            String reason,
            LocalDateTime startTime,
            String consultationType,
            BigDecimal amount,
            ApptPaymentStatus paymentStatus
    ) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.aptDate = aptDate;
        this.status  = status;
        this.reason = reason;
        this.startTime = startTime;
        this.consultationType = consultationType;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
    }
}
