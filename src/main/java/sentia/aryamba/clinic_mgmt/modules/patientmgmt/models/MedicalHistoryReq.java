package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MedicalHistoryReq {


    private String patientId;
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
