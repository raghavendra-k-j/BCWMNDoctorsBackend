package sentia.aryamba.clinic_mgmt.modules.patientmgmt.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RiskDTO {

    String complication;
    Boolean isRisk;
    String planOfmanagement;
}
