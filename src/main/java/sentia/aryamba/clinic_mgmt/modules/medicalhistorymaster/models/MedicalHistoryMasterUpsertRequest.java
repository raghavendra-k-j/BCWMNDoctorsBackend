package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models;

import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryMasterUpsertRequest {

    private Integer medicalHistoryMasterId; // null = create, not null = update
    private String category;
    private String name;
    private String inputType;
    private String options;
    private String displayDefault;
    private Integer displayOrder;
    private Boolean isActive;
    private String inactivatedReason;
}
