package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.NoOptionPosition;

import java.time.LocalDateTime;

/**
 * JPQL Projection for listing medical history master records with basic details
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedHistoryMasterListProj {
    private Long medHistoryMasterId;
    private MedHistoryCategory category;
    private String name;
    private MedHistoryInputType inputType;
    private Boolean displayDefault;
    private Integer displayOrder;
    private String noOptionLabel;
    private NoOptionPosition noOptionPosition;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
