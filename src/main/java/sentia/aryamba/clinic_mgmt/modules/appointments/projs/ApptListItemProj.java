package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;

import java.time.LocalDateTime;

/**
 * DTO representing an Appointment List Item
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptListItem {

    // Basic Appointment Info
    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;

    private ApptStatus status;
    private LocalDateTime holdExpiresAt;

    // Patient Info
    private String patientId;
    private String patientSalutation;
    private String patientName;
    private String patientProfilePictureUrl;

    // Doctor Info
    private Long doctorId;
    private String doctorSalutation;
    private String doctorFirstName;
    private String doctorLastName;
    private String doctorProfilePictureUrl;

    // Slot Info
    private LocalDateTime slotStartsAt;
    private LocalDateTime slotEndsAt;

    // Payment Info
    private ApptPaymentStatus paymentStatus;
    private Boolean isFreeAppointment;

    // Medical Records Info
    private Boolean hasMedicalRecordsToUpload;
    private Boolean isMedicalRecordsUploaded;

    // Audit Info
    private LocalDateTime createdAt;
    private Actor createdBy;
}