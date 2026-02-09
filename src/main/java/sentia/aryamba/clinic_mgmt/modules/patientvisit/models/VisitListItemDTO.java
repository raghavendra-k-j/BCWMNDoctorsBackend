package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VisitListItemDTO {

    // Visit History
    private Integer visitId;
    private String consultationMode;
    private String doctorName;
    private String visitCategory;
    private String visitType;
    private LocalTime visitTime;
    private String complaints;
    private String diagnosis;
    private LocalDate followUpDate;
    private LocalDate visitDate;
    private String risks;

    // Entity → DTO
    public static VisitListItemDTO toDTO(VisitHistoryEntity entity) {
        if (entity == null) return null;

        VisitListItemDTO dto = new VisitListItemDTO();
        dto.setVisitId(entity.getVisitId());
        dto.setComplaints(entity.getComplaints());
        dto.setDiagnosis(entity.getDiagnosis());
        dto.setDoctorName(entity.getDoctorName());
        dto.setRisks(entity.getRisks());
        dto.setVisitDate(entity.getVisitDate());
        dto.setVisitTime(entity.getVisitTime());
        dto.setVisitCategory(entity.getVisitCategory());
        dto.setVisitType(entity.getVisitType());
        dto.setConsultationMode(entity.getConsultationMode());
        dto.setFollowUpDate(entity.getFollowupDate());
        return dto;
    }


}
