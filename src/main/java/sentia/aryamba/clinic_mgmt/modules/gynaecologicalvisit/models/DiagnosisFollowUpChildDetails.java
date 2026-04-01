package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;


import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisFollowupEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisFollowUpChildDetails {


    private Long diagnosisFollowupId;
    private Integer finalVisitId;

    private String origin;

    private LocalDateTime followUpVisitDate;


    private String diagnosisName;
    private LocalDate identifiedDate;
    private Long visitDiagnosisId;
    private String diagnosisStatus;

    private String treatment;

    private String notes;

    public static DiagnosisFollowUpChildDetails fromEntity(DiagnosisFollowupEntity entity) {

        return DiagnosisFollowUpChildDetails.builder()
                .diagnosisFollowupId(entity.getDiagnosisFollowupId())
                .visitDiagnosisId(entity.getVisitDiagnosisId())
                .finalVisitId(entity.getVisitId())
                .origin(entity.getInitialOrigin())
                .diagnosisStatus(entity.getDiagnosisStatus())
                .notes(entity.getNotes())
                .treatment(entity.getTreatment())
                .build();
    }
}
