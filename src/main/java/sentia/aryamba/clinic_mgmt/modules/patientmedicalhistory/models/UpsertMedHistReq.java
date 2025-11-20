package sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UpsertMedHistReq {

    private String  medWomanid;
    private String  medPasthistory;
    private String  medPersonalhistory;
    private String  medFamilyhistory;
    private String  medPresentmedication;
}
