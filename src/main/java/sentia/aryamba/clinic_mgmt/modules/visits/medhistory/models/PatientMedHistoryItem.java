package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response model for patient medical history item.
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientMedHistoryItem {

    /**
     * ID of the patient's medical history record.
     * Null if the patient has not yet provided a value for this item.
     */
    private Long patientMedHistoryId;

    /**
     * Master ID of the medical history item.
     */
    private Long medHistoryMasterId;

    /**
     * Patient's text value (for FREE_TEXT input type).
     */
    private String textValue;

    /**
     * List of selected option IDs (for SELECT input types).
     */
    private List<Long> selectedOptionIds;

    /**
     * "Since" field - when the condition started.
     */
    private String since;

    /**
     * Notes for this medical history item.
     */
    private String notes;

    /**
     * Whether this is marked as a risk.
     */
    private Boolean isRisk;

    /**
     * Plan of management for this condition.
     */
    private String planOfManagement;

    /**
     * When the patient record was created.
     */
    private LocalDateTime createdAt;
}