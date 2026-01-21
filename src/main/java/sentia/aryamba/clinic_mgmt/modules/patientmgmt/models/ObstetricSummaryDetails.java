package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ObstetricSummaryDetails {

    private Integer obsSummaryId;
    private Long branchId;
    private String patientId;

    private Integer gravida;
    private Integer para;

    private Integer totalTermBirths;
    private Integer totalPretermBirths;
    private Integer totalAbortions;

    private Integer totalLivingChildren;
    private Integer totalMiscarriages;
    private Integer ectopic;



    // Audit
    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;

}
