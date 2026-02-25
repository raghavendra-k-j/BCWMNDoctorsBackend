package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO containing medical history master option details.
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MedHistoryMasterOptionDetails {
    private Long medHistoryMasterOptionId;
    private Long medHistoryMasterId;
    private String name;
    private Integer displayOrder;
    private Boolean isActive;
    private Long usageCount;
}