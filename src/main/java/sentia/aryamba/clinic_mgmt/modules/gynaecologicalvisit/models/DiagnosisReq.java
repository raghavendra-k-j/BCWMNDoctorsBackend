package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisReq {

    private Long visitDiagnosisId;
    private String patientId;
    private Integer visitId;
    private Integer diagCode;
    private String diagnosisName;
//    private LocalDate identifiedDate;
    private String icdCode;



    private String diagnosisInitialStatus;


    private String diagnosisTreatment;

    private String diagnosisFinalStatus;

    private Integer diagnosisFinalVisitId;

    private LocalDate diagnosisResolvedDate;

    private String notes;
}
