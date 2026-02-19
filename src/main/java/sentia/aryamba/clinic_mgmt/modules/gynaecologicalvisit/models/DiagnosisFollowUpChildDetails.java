package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;


import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosisFollowUpChildDetails {


    private Integer finalVisitId;

    private String origin;

    private LocalDateTime followUpVisitDate;


    private String diagnosisName;
    private Long visitDiagnosisId;
    private String diagnosisStatus;

    private String treatment;

    private String notes;
}
