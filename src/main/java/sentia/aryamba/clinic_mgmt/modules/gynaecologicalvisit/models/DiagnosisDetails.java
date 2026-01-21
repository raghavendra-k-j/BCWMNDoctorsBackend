package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisDetails {

    private Long visitDiagnosisId;
    private String patientId;
    private Long visitId;
    private String visitType;
    private String icdCode;
    private String diagnosisInitialStatus;
    private String diagnosisTreatment;
    private String diagnosisFinalStatus;
    private Integer diagnosisFinalVisitId;
    private LocalDate diagnosisResolvedDate;
    private String notes;

    private Integer createdBy;
    private LocalDateTime createdAt;
    private Integer updatedBy;
    private LocalDateTime updatedAt;
}
