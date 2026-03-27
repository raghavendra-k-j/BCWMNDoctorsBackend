package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Thrown when an account setup link/session is expired.
 */
@Getter
public class AccountSetupEntityExpiredException extends AccountSetupException {

    private final UserType userType;

    public AccountSetupEntityExpiredException(UserType userType) {
        super("Account setup entity is expired");
        this.userType = userType;
    }
}
