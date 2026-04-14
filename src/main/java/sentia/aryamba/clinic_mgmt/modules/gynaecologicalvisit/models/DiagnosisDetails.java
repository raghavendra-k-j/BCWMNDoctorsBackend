package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisDetails {

    private Long visitDiagnosisId;
    private String patientId;
    private Integer visitId;
    private String visitType;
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
    private LocalDate visitDate;

    private Integer createdBy;
    private LocalDateTime createdAt;
    private Integer updatedBy;
    private LocalDateTime updatedAt;

    private List<DiagnosisFollowUpDetails> followUps;

}
