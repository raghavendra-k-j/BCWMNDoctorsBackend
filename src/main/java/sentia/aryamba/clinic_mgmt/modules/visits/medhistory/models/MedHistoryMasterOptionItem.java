package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Represents a single option belonging to a {@link MedHistoryMasterListItem}.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedHistoryMasterOptionItem {
    private Long medHistoryMasterOptionId;
    private String name;
    private Integer displayOrder;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
