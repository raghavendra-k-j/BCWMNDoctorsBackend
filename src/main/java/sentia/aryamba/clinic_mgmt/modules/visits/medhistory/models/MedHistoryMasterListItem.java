package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.NoOptionPosition;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Represents a single medical history master record returned in a list query response.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedHistoryMasterListItem {
    private Long medHistoryMasterId;
    private MedHistoryCategory category;
    private String name;
    private MedHistoryInputType inputType;
    private List<MedHistoryMasterOptionItem> options;
    private Boolean displayDefault;
    private Integer displayOrder;
    private String noOptionLabel;
    private NoOptionPosition noOptionPosition;
    private Boolean isActive;
    private LocalDateTime createdAt;
}