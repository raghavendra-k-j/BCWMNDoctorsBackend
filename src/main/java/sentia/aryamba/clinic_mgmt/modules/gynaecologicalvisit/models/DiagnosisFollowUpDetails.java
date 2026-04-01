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
public class DiagnosisFollowUpDetails {

    private Long diagnosisFollowupId;

    private String diagnosisName;

    private LocalDate identifiedDate;

    private String patientId;

    private Long visitDiagnosisId;

    private Integer visitId;

    private String initialOrigin;

    private String status;

    private String finalStatus;
    private String notes;
    private String treatment;


    private LocalDateTime visitDate;


    private List<DiagnosisFollowUpChildDetails> followUpChildDetails;
}
