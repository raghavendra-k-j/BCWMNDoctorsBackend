package sentia.aryamba.clinic_mgmt.modules.patientreports.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientUploadedReportDTO {

   /* private  final StaffRepo staffRepo;
    private final BranchRepo branchRepo;
    private  final RoleRepo roleRepo;*/

    private Long id;
   /* private Long facilitId;
    private Long branchId;
    private Long patientId;
    private Integer visitId;
    private Long doctorId;*/

    private String  patientId;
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
    private String updatedBy;

    /*public PatientUploadedReportDTO()
    {

    }

    public PatientUploadedReportDTO(Long patientUploadedReportId, String reportOriginalName, String s) {

        this.id = patientUploadedReportId;
        this.reportOriginalName = reportOriginalName;
        this.fileName = s;
    }
*/

  /*  // Entity → DTO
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
        Long createdBy = Long.parseLong(entity.getCreatedBy());
        var staffEntity = staffRepo.findById(createdBy);
        var roleEntity = roleRepo.findById(staffEntity.get().getRoleId());
        dto.setUpdatedBy(staffEntity.get().getFullName() +" - "+roleEntity.get().getName());
        return dto;
    }*/

}
