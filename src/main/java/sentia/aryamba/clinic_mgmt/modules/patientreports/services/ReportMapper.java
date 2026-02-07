package sentia.aryamba.clinic_mgmt.modules.patientreports.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDTO;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

@Service
@RequiredArgsConstructor
public class ReportMapper {

    private final StaffRepo staffRepo;
    private final RoleRepo roleRepo;


    public PatientUploadedReportDTO toDTO(PatientUploadedReport entity) {
        if (entity == null) return null;

        PatientUploadedReportDTO dto = new PatientUploadedReportDTO();
        dto.setId(entity.getPatientUploadedReportId());
        dto.setPatientId(entity.getPatientId());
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

        String updatedBy = entity.getUpdatedBy();
        if (entity.getPatientId().equalsIgnoreCase(entity.getUpdatedBy())) {
            dto.setUpdatedBy("Patient");
        } else {
            staffRepo.findById(Long.parseLong(updatedBy)).ifPresent(staff -> {
                roleRepo.findById(staff.getRoleId()).ifPresent(role -> {
                    dto.setUpdatedBy(staff.getFullName() + " - " + role.getName());
                });
            });
        }

        return dto;
    }
}
