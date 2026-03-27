package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Exception thrown when password validation fails during account setup.
 */
public class InvalidPasswordException extends PasswordSetupException {
    public InvalidPasswordException(String message) {
        super(message);
    }
}
