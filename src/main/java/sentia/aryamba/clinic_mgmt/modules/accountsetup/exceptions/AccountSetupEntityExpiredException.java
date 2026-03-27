package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when an account setup link/session is expired.
 */
public class AccountSetupEntityExpiredException extends AccountSetupException {

    public AccountSetupEntityExpiredException() {
        super("Account setup entity is expired");
    }
}
