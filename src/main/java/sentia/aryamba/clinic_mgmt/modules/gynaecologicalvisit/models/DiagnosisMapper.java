package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;

public class DiagnosisMapper {

    public static DiagnosisDetails toResponse(DiagnosisEntity entity) {
        return DiagnosisDetails.builder()
                .visitDiagnosisId(entity.getVisitDiagnosisId())
                .patientId(entity.getPatientId())
                .visitId(entity.getVisitId())
                .visitType(entity.getVisitType())
                .diagCode(entity.getDiagCode())
                .diagnosisName(entity.getDiagnosisName())
//                .identifiedDate(entity.getIdentifiedDate())
                .icdCode(entity.getIcdCode())
                .diagnosisInitialStatus(entity.getDiagnosisInitialStatus())
                .diagnosisFinalStatus(entity.getDiagnosisFinalStatus())
                .diagnosisTreatment(entity.getDiagnosisTreatment())
                .diagnosisFinalVisitId(entity.getDiagnosisFinalVisitId())
                .diagnosisResolvedDate(entity.getDiagnosisResolvedDate())
                .notes(entity.getNotes())
                .visitDate(entity.getCreatedAt().toLocalDate())
                .build();
    }
}
