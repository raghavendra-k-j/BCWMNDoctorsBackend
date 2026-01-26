package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptListItem {

    // Basic Appointment Info
    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;

    private ApptStatus status;

    // Patient Info
    private String patientId;
    private String patientName;

    private Long doctorId;
    private String doctorFirstName;
    private String doctorLastName;

    // Slot Info
    private LocalDateTime slotStartsAt;
    private LocalDateTime slotEndsAt;

    // Payment Info
    private ApptPaymentStatus paymentStatus;
    private Boolean isFreeAppointment;
    private Boolean hasRecordsToUpload;

    // Audit Info
    private LocalDateTime createdAt;
}
