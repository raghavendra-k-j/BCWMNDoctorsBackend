package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryMasterListDTO {

    private Integer medicalHistoryMasterId;
    private String category;
    private String name;
    private String inputType;
    private Boolean isActive;
    private Integer displayOrder;
}
