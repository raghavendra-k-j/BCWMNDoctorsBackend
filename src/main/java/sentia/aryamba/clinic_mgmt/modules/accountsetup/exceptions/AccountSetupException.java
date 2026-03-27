package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Base runtime exception for account setup flow failures.
 * Provides a common parent for account setup domain errors.
 */
public abstract class AccountSetupException extends RuntimeException {

    protected AccountSetupException(String message) {
        super(message);
    }
}
