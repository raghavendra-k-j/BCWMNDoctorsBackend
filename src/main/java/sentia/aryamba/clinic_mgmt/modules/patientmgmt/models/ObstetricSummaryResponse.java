package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class ObstetricSummaryResponse {

    private int gravida;
    private int para;
    private int totalAbortions;
    private int totalLivingChildren;
}
