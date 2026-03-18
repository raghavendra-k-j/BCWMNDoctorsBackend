package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
@NoArgsConstructor
public class VisitListItemDTO {

    // Visit History
    private Integer visitId;
    private String consultationMode;
    private String doctorName;
    private String visitCategory;
    private String visitType;
    private LocalTime visitTime;
    private String patientStatus;
    private String complaints;
    private String diagnosis;
    private LocalDate followUpDate;
    private LocalDate visitDate;
    private String risks;
    private String test;
    private String scans;
    private String planOfManagement;

    // Entity → DTO
    public static VisitListItemDTO toDTO(VisitHistoryEntity entity, List<InvestigationHistoryEntity> orDefault,
                                         String doctorName) {
        if (entity == null) return null;

        VisitListItemDTO dto = new VisitListItemDTO();
        dto.setVisitId(entity.getVisitId());
        dto.setComplaints(entity.getComplaints());
        dto.setDiagnosis(entity.getDiagnosis());
        dto.setDoctorName(doctorName);
        dto.setRisks(entity.getRisks());
        dto.setVisitDate(entity.getVisitDate());
        dto.setVisitTime(entity.getVisitTime());
        dto.setVisitCategory(entity.getVisitCategory());
        dto.setVisitType(entity.getVisitType());
        dto.setConsultationMode(entity.getConsultationMode());
        dto.setFollowUpDate(entity.getFollowupDate());
        dto.setPatientStatus(entity.getVisitPatientStatus());
        dto.setPlanOfManagement(entity.getPlanOfManagement());
        if(orDefault!=null && orDefault.size()>0) {
            dto.setScans(orDefault.get(0).getScans());
            dto.setTest(orDefault.get(0).getTest());
        }


        return dto;
    }


    public VisitListItemDTO(
            Integer visitId,
            String consultationMode,
            String doctorName,
            String visitCategory,
            String visitType,
            LocalTime visitTime,
            String complaints,
            String diagnosis,
            LocalDate followUpDate,
            LocalDate visitDate,
            String risks, String planOfManagement
    ) {
        this.visitId = visitId;
        this.consultationMode = consultationMode;
        this.doctorName = doctorName;
        this.visitCategory = visitCategory;
        this.visitType = visitType;
        this.visitTime = visitTime;
        this.complaints = complaints;
        this.diagnosis = diagnosis;
        this.followUpDate = followUpDate;
        this.visitDate = visitDate;
        this.risks = risks;
        this.planOfManagement  = planOfManagement;
    }

}
