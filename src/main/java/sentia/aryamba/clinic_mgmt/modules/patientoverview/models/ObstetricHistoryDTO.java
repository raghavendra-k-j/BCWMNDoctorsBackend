package sentia.aryamba.clinic_mgmt.modules.patientoverview.models;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ObstetricHistoryDTO {

    String risk;
    String planOfManagement;
    Boolean hasRisk;
}
