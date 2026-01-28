package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Builder
@Getter
@Setter
public class DiagnosisFlowDetails {


//    DiagnosisDetails diagnosisDetails;
//    DiagnosisFollowUpDetails diagnosisFollowUpDetails;

    private Integer visitDiagnosisId;
    private String patientId;
    private Integer visitId;
    private String visitType;
    private String icdCode;
    private String diagnosisInitialStatus;
    private String diagnosisTreatment;
    private String diagnosisFinalStatus;
    private Integer diagnosisFinalVisitId;
    private LocalDate diagnosisResolvedDate;
    private String notes;

    private List<DiagnosisFollowUpDetails> followUps;



    private Long diagnosisFollowupId;



    private Boolean initialOrigin;

    private String diagnosisStatus;

    private String treatment;

}
