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

    /**
     * Unique identifier of the medical history master option.
     */
    private Long medHistoryMasterOptionId;

    /**
     * ID of the parent medical history master.
     */
    private Long medHistoryMasterId;

    /**
     * Display name of the option.
     */
    private String name;

    /**
     * Display order for sorting.
     */
    private Integer displayOrder;

    /**
     * Whether the option is active.
     */
    private Boolean isActive;
}