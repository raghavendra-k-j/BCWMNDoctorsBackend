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
    private Integer diagId;
    private String diagnosisName;
    private String icdCode;


    /**
     * Example: CLINICAL / CONFIRMED
     */
    private String diagnosisInitialStatus;

    /**
     * Example: MEDICATION / SURGERY / OBSERVATION
     */
    private String diagnosisTreatment;

    /**
     * Optional – set when diagnosis is closed
     */
    private String diagnosisFinalStatus;

    private Integer diagnosisFinalVisitId;

    private LocalDate diagnosisResolvedDate;

    private String notes;
}
