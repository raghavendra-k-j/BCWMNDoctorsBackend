package sentia.aryamba.clinic_mgmt.modules.authentication.exceptions;

/**
 * Thrown when a user attempts to authenticate with an incorrect password.
 */
public class AccountIncorrectPasswordException extends AuthException {

    public AccountIncorrectPasswordException() {
        super("Incorrect password.");
    }

    public AccountIncorrectPasswordException(String message) {
        super(message);
    }

}
