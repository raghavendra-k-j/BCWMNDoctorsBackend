package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when a user account is inactive during account setup initiation.
 * Indicates the user exists but their account has been deactivated.
 */
public class AccountSetupUserInactiveException extends AccountSetupException {

    public AccountSetupUserInactiveException() {
        super("User account is inactive");
    }
}
