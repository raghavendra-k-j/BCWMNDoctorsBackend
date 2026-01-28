package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models;

import jakarta.persistence.Column;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.constants.GynaecologyConstants;

import java.time.LocalDate;
import java.time.Year;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GynaecologyDetails {

    private Long gyneVisitId;
    private String patientId;
    private Long visitId;
    private String presentComplaints;
    private String menstrualStatus;
    private String cervicalScreeningDone;
    private String cervicalScreeningType;
    private LocalDate cervicalScreeningDate;
    private String cervicalScreeningResult;
    private LocalDate lmp;
    private Year menopauseAttainedYear;
    private Integer para;
    private String contraception;
    private String menstrualPattern;
    private Integer menarche;
    private String flow;
    private Integer cycleLength;
    private Integer bleedingDuration;
    private String painWithPeriods;
    private Integer painDuration;
    private Boolean interMenstrualSpotting;
    private Boolean postcoitalBleeding;
    private String micturition;
    private String bowels;
    private String weightChanges;
    private String micturitionComments;
    private String bowelsComments;
    private String weightChangeComments;
}
