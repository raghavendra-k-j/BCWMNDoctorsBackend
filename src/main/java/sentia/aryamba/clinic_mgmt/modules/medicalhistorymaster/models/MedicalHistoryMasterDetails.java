package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models;

import lombok.*;

import java.time.LocalDateTime;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalHistoryMasterDetails {

    private Integer medicalHistoryMasterId;
    private String category;
    private String name;
    private String inputType;
    private String options;
    private String displayDefault;
    private Integer displayOrder;
    private Boolean isActive;
    private LocalDateTime activatedAt;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;
}
