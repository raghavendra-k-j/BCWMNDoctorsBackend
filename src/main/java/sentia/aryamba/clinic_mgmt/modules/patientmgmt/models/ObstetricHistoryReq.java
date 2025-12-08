package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Year;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ObstetricHistoryReq {

    private Long patientId;
    private Integer pregnancyNo;
    private Year pregnancyYear;
    private String pregnancyOutcome;
    private String gestationalAge;
    private String modeOfDelivery;
    private String babyGender;
    private String babyWeight;
    private String risks;
    private String remarks;
}
