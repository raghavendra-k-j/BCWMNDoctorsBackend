package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientreports.constants.PatientUploadedReportConstants;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientUploadedReportDetails {


    @NotNull
    private Long patientUploadedReportId;
    private Long appointmentId;
    private Long branchId;
    @NotNull
    private String patientId;
    private Long visitId;
    private Long doctorId;
    private String visitType;
    private String reportType;
    private String reportName;
    private String reportUrl;
    private LocalDateTime reportDoneAt;
    private String reportDoneLocation;
    private String reportDoneFacilityName;
    private LocalDateTime reviewedAt;
    private String description;
    private String doctorComments;
    private String reportOriginalName;


    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    // Audit Info
    private LocalDateTime createdAt;
    private StaffActor creator;
    private LocalDateTime updatedAt;
    private StaffActor updater;

}
