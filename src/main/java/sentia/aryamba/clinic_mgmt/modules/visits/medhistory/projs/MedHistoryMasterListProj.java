package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedHistoryMasterListProj {
    private Long medHistoryMasterId;
    private Long facilityId;
    private MedHistoryCategory category;
    private String name;
    private MedHistoryInputType inputType;
    private String optionsStr;
    private Boolean displayDefault;
    private Integer displayOrder;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
