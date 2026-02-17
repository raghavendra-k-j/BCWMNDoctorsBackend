package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PreviousDiagnosisDetails {

    private Long visitDiagnosisId;
    private String patientId;
    private Integer visitId;
    private String origin;
    private String status;
    private String planOfMangement;
    private String advice;
    private String diagnosisName;
    private Integer diagnosisId;
    private String icdCode;

}
