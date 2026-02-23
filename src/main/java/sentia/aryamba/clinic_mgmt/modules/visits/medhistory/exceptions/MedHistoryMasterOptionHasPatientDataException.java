package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions;

import lombok.Getter;

/**
 * Exception thrown when attempting to delete a medical history master option
 * that has existing patient data links.
 * <p>
 * The user cannot remove this option; they must either deactivate it or rename it as an alternative.
 * <p>
 * Code Review: COMPLETED
 */
@Getter
public class MedHistoryMasterOptionHasPatientDataException extends MedHistoryMasterUpsertException {

    private final Long medHistoryMasterOptionId;
    private final Long medHistoryMasterId;
    private final String optionName;
    private final long patientDataCount;

    public MedHistoryMasterOptionHasPatientDataException(
            Long medHistoryMasterOptionId,
            Long medHistoryMasterId,
            String optionName,
            long patientDataCount
    ) {
        super(buildMessage(optionName, patientDataCount));
        this.medHistoryMasterOptionId = medHistoryMasterOptionId;
        this.medHistoryMasterId = medHistoryMasterId;
        this.optionName = optionName;
        this.patientDataCount = patientDataCount;
    }

    private static String buildMessage(String optionName, long patientDataCount) {
        return String.format(
                "You cannot remove this option '%s' as it is used by %d patient record(s). " +
                        "You can either only deactivate or Rename as an alternative.",
                optionName, patientDataCount
        );
    }
}
