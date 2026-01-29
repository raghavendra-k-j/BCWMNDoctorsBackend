package sentia.aryamba.clinic_mgmt.modules.patientvisit.models;

import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.constants.InvestigationHistoryConstants;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.InvestigationHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.PrescriptionDetailsEntity;

import java.time.LocalDateTime;

@Getter
@Setter
public class InvestigationHistoryDTO {

    private Integer investigationId;

    private Long branchId;

    private Long doctorId;

    private String patientId;

    private Integer visitId;

    private String visitType;

    private Integer noteId;

    private LocalDateTime prescribedAt;

    private String test;

    private String scans;

    private String doctorPresUrl;

    private String testUpdatedStatus;

    private String scanUpdatedStatus;


    public static InvestigationHistoryDTO toDTO(InvestigationHistoryEntity entity) {
        if (entity == null)
            return null;

        InvestigationHistoryDTO dto = new InvestigationHistoryDTO();
        dto.setInvestigationId(entity.getInvestigationId());
        dto.setBranchId(entity.getBranchId());
        dto.setPatientId(entity.getPatientId());
        dto.setNoteId(entity.getNoteId());
        dto.setScans(entity.getScans());
        dto.setTest(entity.getTest());
        dto.setDoctorId(entity.getDoctorId());
        dto.setDoctorPresUrl(entity.getDoctorPresUrl());
        dto.setScans(entity.getScans());
//        dto.setDoctorId(entity.getdo());
        dto.setScanUpdatedStatus(entity.getScanUpdatedStatus());
        dto.setVisitId(entity.getVisitId());
        dto.setVisitType(entity.getVisitType());
        dto.setTestUpdatedStatus(entity.getTestUpdatedStatus());


        return  dto;
    }
}
