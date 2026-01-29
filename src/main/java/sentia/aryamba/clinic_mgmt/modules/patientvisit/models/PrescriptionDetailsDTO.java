package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.PrescriptionNotesConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;

@Getter
@Setter
public class PrescriptionDetailsDTO {


    private Integer presscriptionId;
    private Long branchId;

    private Long doctorId;

    private String patientId;

    private Integer visitId;

    private String visitType;

    private Integer noteId;
    private Boolean isCurrentMedication;

    private String medName;

    private String dose;

    private String frequency;

    private String duration;

   private String instructions;
    private String url;
    private String meanTime;

    public static PrescriptionDetailsDTO toDTO(PrescriptionDetailsEntity entity) {
        if (entity == null)
            return null;

        PrescriptionDetailsDTO dto = new PrescriptionDetailsDTO();
        dto.setPresscriptionId(entity.getPresscriptionId());
        dto.setDose(entity.getDose());
        dto.setIsCurrentMedication(entity.getIsCurrentMedication());
        dto.setBranchId(entity.getBranchId());
        dto.setDuration(entity.getDuration());
        dto.setFrequency(entity.getFrequency());
        dto.setInstructions(entity.getInstructions());
        dto.setPatientId(entity.getPatientId());
        dto.setVisitId(entity.getVisitId());
        dto.setUrl(entity.getUrl());
//        dto.setDoctorId(entity.getdo());
        dto.setMeanTime(entity.getMeanTime());
        dto.setMedName(entity.getMedName());
        dto.setIsCurrentMedication(entity.getIsCurrentMedication());
        dto.setNoteId(entity.getNoteId());
        dto.setVisitId(entity.getVisitId());


        return  dto;
    }
}
