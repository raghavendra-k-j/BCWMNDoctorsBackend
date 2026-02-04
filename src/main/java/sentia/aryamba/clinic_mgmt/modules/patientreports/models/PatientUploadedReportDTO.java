package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import lombok.Data;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;

import java.time.LocalDateTime;

@Data
public class PatientUploadedReportDTO {

    private Long id;
   /* private Long facilitId;
    private Long branchId;
    private Long patientId;
    private Integer visitId;
    private Long doctorId;*/

    private String fileName;
    private String fileType;
    private LocalDateTime uploadDate;
    private String fileUrl; // <-- URL here
    private String facilityName;
    private String description;
    private String reportType;
    private String reportDoneLocation;
    private String reportOriginalName;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    /*public PatientUploadedReportDTO()
    {

    }

    public PatientUploadedReportDTO(Long patientUploadedReportId, String reportOriginalName, String s) {

        this.id = patientUploadedReportId;
        this.reportOriginalName = reportOriginalName;
        this.fileName = s;
    }
*/

    // Entity → DTO
    public static PatientUploadedReportDTO toDTO(PatientUploadedReport entity) {
        if (entity == null) return null;

        PatientUploadedReportDTO dto = new PatientUploadedReportDTO();
        dto.setId(entity.getPatientUploadedReportId());
        dto.setFileName(entity.getReportName());
        dto.setReportDoneLocation(entity.getReportDoneLocation());
        dto.setReportType(entity.getReportType());
        dto.setDescription(entity.getDescription());
        dto.setFileUrl(entity.getReportUrl());
        dto.setFileType(entity.getReportType());
        dto.setUploadDate(entity.getReportDoneAt());
        dto.setFacilityName(entity.getReportDoneFacilityName());
        dto.setReportOriginalName(entity.getReportOriginalName());
        dto.setCreatedDate(entity.getCreatedAt());
        dto.setUpdatedDate(entity.getUpdatedAt());
        return dto;
    }

}
