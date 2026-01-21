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
public class MedicalHistoryDetails {

    private Integer medHistoryId;
    private Long branchId;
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

    // Audit
    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;
}
