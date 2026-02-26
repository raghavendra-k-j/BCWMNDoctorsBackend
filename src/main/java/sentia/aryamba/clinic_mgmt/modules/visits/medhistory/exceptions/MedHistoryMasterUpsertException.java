package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions;

/**
 * Base exception for medical history master upsert operations.
 * <p>
 * Code Review: COMPLETED
 */
public class MedHistoryMasterUpsertException extends Exception {

    public MedHistoryMasterUpsertException(String message) {
        super(message);
    }

    public MedHistoryMasterUpsertException(String message, Throwable cause) {
        super(message, cause);
    }
}