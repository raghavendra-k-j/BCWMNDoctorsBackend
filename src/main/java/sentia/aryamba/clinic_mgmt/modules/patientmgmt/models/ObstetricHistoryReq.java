package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ObstetricHistoryReq {

    private Long patientId;
    private Integer pregnancyNo;
    private LocalDate pregnancyYear;
    private String pregnancyOutcome;
    private String gestationalAge;
    private String modeOfDelivery;
    private String babyGender;
    private String babyWeight;
    private String risks;
    private String remarks;
}
