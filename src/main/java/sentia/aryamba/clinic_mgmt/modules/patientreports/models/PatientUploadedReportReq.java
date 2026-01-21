package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientUploadedReportReq {

    private Long patientUploadedReportId;
    private Long appointmentId;
    private Long branchId;
    private String patientId;
    private Long visitId;
    private Long doctorId;
    private String visitType;
    private String reportName;
    private String reportType;
    private String reportUrl;
    private LocalDateTime reportDoneAt;
    private String reportDoneLocation;
    private String reportDoneFacilityName;
    private LocalDateTime reviewedAt;
    private String description;
    private String doctorComments;
    private String reportOriginalName;

}
