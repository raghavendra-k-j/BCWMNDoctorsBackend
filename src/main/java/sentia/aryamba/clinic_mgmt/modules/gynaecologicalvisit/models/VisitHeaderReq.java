package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitHeaderReq {

    private Integer visitHeaderId;
    private Integer facilityId;
    private Integer branchId;
    private String patientId;
    private Long apptId;
    private Boolean completeAppt;
    private String consultationMode;
    private Long seenBy;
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
    private String followUpUnit;
    private Integer followUpValue;
}
