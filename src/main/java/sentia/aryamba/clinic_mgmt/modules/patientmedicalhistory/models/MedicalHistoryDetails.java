package sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedicalHistoryDetails {

    private Long  autoId;
    private Long  facilityId;
    private Long  branchId;
    private String  medWomanid;
    private String  medPasthistory;
    private String  medPersonalhistory;
    private String  medFamilyhistory;
    private String  medPresentmedication;
    private LocalDateTime createdAt;
    private StaffActor creator;
    private LocalDateTime updatedAt;
    private StaffActor updater;
    private Set<String> permissions = new HashSet<>();
}
