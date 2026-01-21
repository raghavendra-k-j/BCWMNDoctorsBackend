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
public class ObstetricSumaryReq {

    private String patientId;

    private Integer gravida;
    private Integer para;

    private Integer totalTermBirths;
    private Integer totalPretermBirths;
    private Integer totalAbortions;

    private Integer totalLivingChildren;
    private Integer totalMiscarriages;
    private Integer ectopic;
}
