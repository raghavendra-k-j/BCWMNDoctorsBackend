package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GynaeVisitListItemDTO {


    // Visit History
    private Integer visitId;
    private String consultationMode;
//    private String doctorName;
//    private String visitCategory;
    private String  visitType;

    private LocalDate followUpDate;
    private LocalDate visitDate;
    private String labs;
    private String scans;
//    private String presentCompliants;
//    private String doctorPrivateNotes;
//    private String followUpMode;
//    private String followUpInstructions;

    // Entity → DTO
    public static GynaeVisitListItemDTO toDTO(VisitHeaderEntity entity) {
        if (entity == null) return null;

        GynaeVisitListItemDTO dto = new GynaeVisitListItemDTO();
        dto.setVisitId(entity.getVisitId());

//        dto.setDoctorName(entity.getDoctorName());
        dto.setVisitDate(entity.getVisitDate());
//        dto.setVisitCategory(entity.getVisitCategory());
        dto.setConsultationMode(entity.getConsultationMode());
        dto.setFollowUpDate(entity.getFollowUpDate());
//        dto.setLabs(entity.getClass);
//        dto.setDoctorPrivateNotes(entity.getDoctorPrivateNotes());
//        dto.setFollowUpMode(entity.getFollowUpMode());
//        dto.setFollowUpInstructions(entity.getFollowUpInstruction());
//        dto.setPresentCompliants(entity.p);
        return dto;
    }
}
