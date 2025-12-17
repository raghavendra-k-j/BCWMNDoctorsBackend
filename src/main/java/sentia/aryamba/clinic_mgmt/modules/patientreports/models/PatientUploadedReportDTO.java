package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import lombok.Data;

@Data
public class PatientUploadedReportDTO {

    private Long id;
    private String fileName;
    private String fileType;
    private String uploadDate;
    private String fileUrl; // <-- URL here
    private String facilityName;
    private String description;
    private String reportType;
    private String reportDoneLocation;
}
