package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions;

import lombok.Getter;

/**
 * Exception thrown when attempting to hard-delete a medical history master option
 * that has existing patient data usage.
 * <p>
 * The user must either deactivate or rename the option instead.
 */
@Getter
public class MedHistoryOptionUsedException extends MedHistoryMasterUpsertException {

    private final Long medHistoryMasterOptionId;
    private final String optionName;
    private final long patientDataCount;

    public MedHistoryOptionUsedException(
            Long medHistoryMasterOptionId,
            String optionName,
            long patientDataCount
    ) {
        super(String.format(
                "Cannot delete option '%s' (ID: %d) because it is used by %d patient record(s). " +
                        "You can deactivate or rename it instead.",
                optionName, medHistoryMasterOptionId, patientDataCount
        ));
        this.medHistoryMasterOptionId = medHistoryMasterOptionId;
        this.optionName = optionName;
        this.patientDataCount = patientDataCount;
    }
}
