package sentia.aryamba.clinic_mgmt.modules.appointments.projs;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Projection DTO for Appointment List query results.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptListItemProj {

    // Basic Appointment Info
    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;

    private ApptStatus status;
    private LocalDateTime holdExpiresAt;

    private Boolean isExpired;
    private LocalDateTime expiredAt;

    // Patient Info
    private String patientId;
    private String patientName;
    private String patientSalutation;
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
    private ApptPaymentStatus paymentStatus;
    private Boolean isFreeAppointment;
    private BigDecimal refundedAmount;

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
    private String cancellationReasonCode;
    private String cancellationReason;
    private LocalDateTime cancelledAt;
    private Boolean isSystemInitiated;
    private String cancelledById;
    private UserType cancelledByUserType;
    private String cancelledByName;

    private LocalDateTime createdAt;
}