package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.NoOptionPosition;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO containing complete medical history master details including options.
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedHistoryMasterDetails {
    private Long medHistoryMasterId;
    private MedHistoryCategory category;
    private String name;
    private MedHistoryInputType inputType;
    private List<MedHistoryMasterOptionDetails> options;
    private Boolean displayDefault;
    private Integer displayOrder;
    private String noOptionLabel;
    private NoOptionPosition noOptionPosition;
    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactiveReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Actor creator;
    private Actor updater;
    private Long usageCount;
}