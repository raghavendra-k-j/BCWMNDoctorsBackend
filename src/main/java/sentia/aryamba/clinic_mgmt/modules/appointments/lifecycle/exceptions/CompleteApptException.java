package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions;

/**
 * Base exception for appointment completion errors.
 * Similar to CancelApptException, this is the root exception
 * for all completion-related business logic errors.
 */
public class CompleteApptException extends Exception {

    public CompleteApptException(String message) {
        super(message);
    }

    public CompleteApptException(String message, Throwable cause) {
        super(message, cause);
    }
}
