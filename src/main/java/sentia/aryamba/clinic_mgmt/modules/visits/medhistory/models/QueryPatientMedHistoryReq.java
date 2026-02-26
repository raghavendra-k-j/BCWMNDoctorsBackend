package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;

/**
 * Request model for querying patient medical history.
 * <p>
 * Required parameters:
 * - patientId: Always required
 * - visitCategory: Always required
 * - category: Always required
 * <p>
 * Context-specific rules:
 * - OBSTETRICS: pregnancyEpisodeId must be present, visitId must be null
 * - GYNAE: pregnancyEpisodeId must be null, visitId is optional
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class QueryPatientMedHistoryReq {

    @NotBlank
    private String patientId;

    @NotNull
    private VisitCategory visitCategory;

    /**
     * For OBSTETRICS - this value must be present.
     * For GYNAE - this value must be null.
     */
    private Long pregnancyEpisodeId;

    /**
     * For OBSTETRICS - this value must be null.
     * For GYNAE - this value may or may not be present.
     * If provided, filters to specific visit.
     * If not provided, returns all records for the patient in this visit category.
     */
    private Long visitId;

    /**
     * Category of medical history to query.
     */
    @NotNull
    private MedHistoryCategory category;
}