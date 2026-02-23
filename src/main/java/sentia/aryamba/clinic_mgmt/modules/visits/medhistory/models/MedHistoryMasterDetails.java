package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;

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

    /**
     * Unique identifier of the medical history master record.
     */
    private Long medHistoryMasterId;

    /**
     * Facility ID this medical history master belongs to.
     */
    private Long facilityId;

    /**
     * Category of the medical history field.
     */
    private MedHistoryCategory category;

    /**
     * Name of the medical history field.
     */
    private String name;

    /**
     * Input type for capturing data (FREE_TEXT, SINGLE_SELECT, MULTI_SELECT).
     */
    private MedHistoryInputType inputType;

    /**
     * List of options for select-based input types.
     * Null for FREE_TEXT input type.
     */
    private List<MedHistoryMasterOptionDetails> options;

    /**
     * Whether to display this field by default.
     */
    private Boolean displayDefault;

    /**
     * Display order for sorting.
     */
    private Integer displayOrder;

    /**
     * Whether the record is active.
     */
    private Boolean isActive;

    /**
     * Timestamp when the record was created.
     */
    private LocalDateTime createdAt;

    /**
     * Timestamp when the record was last updated.
     */
    private LocalDateTime updatedAt;
}