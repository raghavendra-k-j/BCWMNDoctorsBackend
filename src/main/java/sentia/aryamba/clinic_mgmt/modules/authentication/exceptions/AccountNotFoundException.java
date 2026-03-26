package sentia.aryamba.clinic_mgmt.modules.authentication.exceptions;

/**
 * Thrown when an account is not found.
 */
public class AccountNotFoundException extends AuthException {

    public AccountNotFoundException() {
        super("Account not found.");
    }

    public AccountNotFoundException(String message) {
        super(message);
    }
}
