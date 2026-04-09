package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;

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
    private String routeOfAdministration;



    public Integer getPrescriptionId(){
        return this.presscriptionId;
    }

    public String getMedIntakeTiming() {
        return this.getMeanTime();
    }


    public static PrescriptionDetailsDTO toDTO(PrescriptionDetailsEntity entity) {
        if (entity == null) return null;
        PrescriptionDetailsDTO dto = new PrescriptionDetailsDTO();
        dto.setPresscriptionId(entity.getPresscriptionId());
        dto.setBranchId(entity.getBranchId());
        dto.setDoctorId(entity.getDoctorId());
        dto.setPatientId(entity.getPatientId());
        dto.setVisitId(entity.getVisitId());
        dto.setVisitType(entity.getVisitType());
        dto.setNoteId(entity.getNoteId());
        dto.setIsCurrentMedication(entity.getIsCurrentMedication());
        dto.setMedName(entity.getMedName());
        dto.setDose(entity.getDose());
        dto.setFrequency(entity.getFrequency());
        dto.setDuration(entity.getDuration());
        dto.setInstructions(entity.getInstructions());
        dto.setUrl(entity.getUrl());
        dto.setMeanTime(entity.getMeanTime());
        dto.setRouteOfAdministration(entity.getRouteOfAdministration());
        return dto;
    }
}
