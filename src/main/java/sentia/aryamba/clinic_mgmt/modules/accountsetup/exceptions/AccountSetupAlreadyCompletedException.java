package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when account setup is attempted after completion.
 */
public class AccountSetupAlreadyCompletedException extends AccountSetupException {

    public AccountSetupAlreadyCompletedException() {
        super("Account setup is already completed");
    }
}
