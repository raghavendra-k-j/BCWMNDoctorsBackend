package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UpsertMedHisReq {

    private String pastHistory;
    private Boolean pastHistoryHasRisk;
    private String personalHistory;
    private Boolean personalHistoryHasRisk;
    private String familyHistory;
    private Boolean familyHistoryHasRisk;
    private String presentMedication;
    private String allergies;
    private String surgicalHistory;
}
