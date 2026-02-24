package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.constants.PatientMedHistoryConst;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;

import java.util.List;

/**
 * Dto for upserting patient medical history records.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientMedHistoryUpsertReq {

    @NotNull
    private Long facilityId;

    @NotNull
    private String patientId;

    @NotNull
    private VisitCategory visitCategory;

    /**
     * For {@link VisitCategory#OBSTETRICS} - this value must be present
     * And for other visit categories, this value should be null.
     */
    private Long pregnancyEpisodeId;

    /**
     * For {@link VisitCategory#OBSTETRICS} - this value must be null
     * For {@link VisitCategory#GYNAE} - this value may or may not be present
     * If provided, it will be inserted/updated for specific visit and {@link VisitCategory#GYNAE}
     * If not provided, it will be inserted/updated for {@link VisitCategory#GYNAE}
     */
    private Long visitId;

    /**
     * Category of medical history items to upsert.
     */
    private MedHistoryCategory category;

    /**
     * List of medical history items to be upserted for the patient.
     * Must contain changes
     * - New Items
     * - Items which are to be updated
     */
    private List<Item> items;

    /**
     * Actor who is performing the action
     */
    @NotNull
    private Long actorId;

    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class Item {

        /**
         * ID of the patient's medical history record to update.
         * Null for new records to be created.
         */
        private Long patientMedHistoryId;

        /**
         * Master ID of the medical history item.
         */
        @NotNull
        private Long medHistoryMasterId;

        /**
         * Text value of the medical history item
         * Applicable if input type is FREE_TEXT.
         * Null or Empty for other input types.
         * Null or Empty when no value is provided.
         */
        @TrimmedSize(max = PatientMedHistoryConst.TEXT_VALUE_MAX_LEN)
        private String textValue;

        /**
         * List of selected option IDs for the medical history item.
         * Applicable if input type is SINGLE_SELECT or MULTI_SELECT.
         * Null or Empty for other input types.
         * Null or Empty when no options are selected.
         */
        private List<Long> selectedOptionIds;


        /**
         * Value based Fields
         * If value is not provided, it should be null or empty.
         */
        @TrimmedSize(max = PatientMedHistoryConst.SINCE_MAX_LEN)
        private String since;

        @TrimmedSize(max = PatientMedHistoryConst.NOTES_MAX_LEN)
        private String notes;

        private Boolean isRisk;

        @TrimmedSize(max = PatientMedHistoryConst.PLAN_OF_MANAGEMENT_MAX_LEN)
        private String planOfManagement;
    }

}
