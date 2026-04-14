package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import lombok.*;

import java.time.LocalDate;
import java.time.Year;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GynaecologyReq {

    private Long gyneVisitId;
    private String patientId;
    private Integer visitId;
    private String presentComplaints;
    private String menstrualStatus;
    private String cervicalScreeningDone;
    private String cervicalScreeningType;
    private Year cervicalScreeningDate;
    private String cervicalScreeningResult;
    private String cervicalScreeningComments;

    private LocalDate lmp;
    private Year menopauseAttainedYear;
    private Integer para;
    private String contraception;
    private String menstrualPattern;
    private Integer menarche;
    private String flow;
    private String  cycleLength;
    private String  bleedingDuration;
    private String painWithPeriods;
    private String[] painDuration;
    private String mensturalComments;
    private Boolean interMenstrualSpotting;
    private Boolean postcoitalBleeding;
    private String[] micturition;
    private String bowels;
    private String weightChanges;
    private String micturitionComments;
    private String bowelsComments;
    private String weightChangeComments;
    private String coitalHistory;
}
