package sentia.aryamba.clinic_mgmt.modules.appointment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;

import java.time.LocalDateTime;

@Setter
@Getter
public class AppointmentsDTO {

    @Schema(description = "appointment_id (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer id;
    private Integer facilityId;
    private Integer branchId;
    private String appointmentCode;
    private String patientId;
    private String doctorId;
    private Integer slotId;
    private String appointmentDate;
    private String appointmentStart;
    private String appointmentEnd;
    private String consultationType;
    private String appointmentStatus;
    private String reasonForVisit;
    private String feeCollected;
    private String discount;
    private String paymentStatus;
    private String paymentReference;
    private String meetingLink;
    private String meetingId;
    private String accessToken;
    private String meetingExpiry;
    private String notes;
    private Integer isActive;
    private String createdBy;
    private LocalDateTime createdDate;
    private String updatedBy;
    private LocalDateTime updatedDate;
}
