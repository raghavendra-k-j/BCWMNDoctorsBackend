package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedReq;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class MedicalHistoryReq extends PagedReq {

    private Long patientId;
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
