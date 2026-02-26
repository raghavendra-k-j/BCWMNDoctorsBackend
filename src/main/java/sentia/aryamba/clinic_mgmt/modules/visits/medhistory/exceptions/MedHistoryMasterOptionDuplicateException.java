package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions;

import lombok.Getter;

/**
 * Exception thrown when a duplicate medical history master option exists
 * with the same name within the same medical history master and both are active.
 * <p>
 * Duplicate names are allowed if the existing option is inactive.
 * <p>
 * Code Review: COMPLETED
 */
@Getter
public class MedHistoryMasterOptionDuplicateException extends MedHistoryMasterUpsertException {

    private final String optionName;
    private final Long medHistoryMasterId;

    public MedHistoryMasterOptionDuplicateException(String optionName, Long medHistoryMasterId) {
        super(String.format(
                "Duplicate option '%s' already exists in active records for medical history master with ID %s",
                optionName, medHistoryMasterId
        ));
        this.optionName = optionName;
        this.medHistoryMasterId = medHistoryMasterId;
    }
}
