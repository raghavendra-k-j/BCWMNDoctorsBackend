package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.FetusDTO;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto.RiskDTO;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ObstetricHistoryReq {

    private String patientId;
    private Integer pregnancyNo;
    private Year pregnancyYear;
//    private String pregnancyOutcome;
    private String gestationalAge;
//    private String modeOfDelivery;
//    private String babyGender;
//    private String babyWeight;
    private List<RiskDTO> risks;
    private String remarks;

    private String conceptionMode;
    private Integer fetusCount;
    private List<FetusDTO> fetusDetails;
}
