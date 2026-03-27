package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Base exception for password setup errors during account setup.
 */
public class PasswordSetupException extends AccountSetupException {
    public PasswordSetupException(String message) {
        super(message);
    }
}