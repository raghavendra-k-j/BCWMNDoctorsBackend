package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions;

import lombok.Getter;

/**
 * Exception thrown when a medical history master record is not found.
 * <p>
 * Code Review: COMPLETED
 */
@Getter
public class MedHistoryMasterNotFoundException extends MedHistoryMasterUpsertException {

    private final Long medHistoryMasterId;

    public MedHistoryMasterNotFoundException(Long medHistoryMasterId) {
        super("Medical history master not found with ID: " + medHistoryMasterId);
        this.medHistoryMasterId = medHistoryMasterId;
    }

    public MedHistoryMasterNotFoundException(Long medHistoryMasterId, String message) {
        super(message);
        this.medHistoryMasterId = medHistoryMasterId;
    }
}
