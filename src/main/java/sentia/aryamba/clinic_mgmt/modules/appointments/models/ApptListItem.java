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

    private ApptDerivedStatus derivedStatus;
    private ApptStatus status;
    private LocalDateTime holdExpiresAt;
    private Boolean isExpired;
    private LocalDateTime expiredAt;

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
    private String doctorSpeciality;

    // Slot Info
    private LocalDateTime slotStartsAt;
    private LocalDateTime slotEndsAt;

    // Payment Info
    private ApptDerivedPaymentStatus derivedPaymentStatus;
    private ApptPaymentStatus paymentStatus;
    private Boolean isFreeAppointment;

    // Medical Records Info
    private Boolean hasMedicalRecordsToUpload;
    private Boolean isMedicalRecordsUploaded;

    // Clinical Category Info
    private Long clinicalCategoryId;
    private String clinicalCategoryName;

    // Appt Type Info
    private Long apptTypeId;
    private String apptTypeName;

    // Cancellation Info
    private CancellationInfo cancellationInfo;

    // Audit Info
    private LocalDateTime createdAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CancellationInfo {
        private String cancellationReasonCode;
        private String cancellationReason;
        private LocalDateTime cancelledAt;
        private Actor cancelledByActor;
        private Boolean isSystemCancelled;
    }
}
