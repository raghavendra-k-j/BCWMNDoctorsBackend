package sentia.aryamba.clinic_mgmt.modules.authentication.exceptions;

/**
 * Base Exception used for Authentication
 */
public class AuthException extends Exception {

    public AuthException() {
        super("Authentication error occurred.");
    }

    public AuthException(String message) {
        super(message);
    }

}
