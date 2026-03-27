package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

/**
 * Thrown when the requested account setup record is missing.
 * Indicates the given accountSetupId does not resolve to an entity.
 */
public class AccountSetupEntityNotFoundException extends AccountSetupException {

    public AccountSetupEntityNotFoundException() {
        super("Account setup entity not found");
    }
}
