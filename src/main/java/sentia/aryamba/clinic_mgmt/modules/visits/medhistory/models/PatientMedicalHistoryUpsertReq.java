package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models;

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
 * Request DTO for Creating/Updating/Deleting Patient Medical History records.
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientMedicalHistoryUpsertReq {

    /**
     * Staff who is performing the action
     */
    @NotNull
    private Long staffId;

    /**
     * Visit category the items belongs to
     */
    @NotNull
    private VisitCategory visitCategory;

    /**
     * Medical history category the items belongs to
     */
    @NotNull
    private MedHistoryCategory medHistoryCategory;

    /**
     * Visit Id to which the medical history record belongs to
     */
    private Long visitId;

    /**
     * Pregnancy episode ID to which the medical history record belongs to
     */
    private Long pregnancyEpisodeId;


    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public static class UpsertItem {

        @NotNull
        private Long medHistoryMasterId;

        private List<Long> selectedOptionIds;

        @TrimmedSize(max = PatientMedHistoryConst.TEXT_VALUE_MAX_LEN)
        private String textValue;

        @TrimmedSize(max = PatientMedHistoryConst.SINCE_MAX_LEN)
        private String since;

        @TrimmedSize(max = PatientMedHistoryConst.NOTES_MAX_LEN)
        private String notes;

        @NotNull
        private Boolean isRisk;

        @TrimmedSize(max = PatientMedHistoryConst.PLAN_OF_MANAGEMENT_MAX_LEN)
        private String planOfManagement;
    }
}