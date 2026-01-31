package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitHeaderDetails {

    private Long visitHeaderId;
    private String patientId;
    private Integer visitId;
    private Integer parentVisitId;
    private String visitType;
    private String visitCategory;
    private LocalDate visitDate;
    private LocalTime visitTime;
    private String advice;
    private LocalDate followUpDate;
    private String doctorPrivateNotes;
    private String followUpMode;
    private String followUpInstructions;
}
