package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisFollowUpDetails {

    private Long diagnosisFollowupId;

    private String patientId;

    private Long visitDiagnosisId;

    private Integer visitId;
//    private String visitType;

    private String initialOrigin;

    private String diagnosisStatus;

    private String treatment;

    private String notes;
}
