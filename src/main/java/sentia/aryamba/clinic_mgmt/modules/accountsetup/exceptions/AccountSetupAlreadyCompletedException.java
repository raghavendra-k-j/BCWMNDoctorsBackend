package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Thrown when account setup is attempted after completion.
 */
@Getter
public class AccountSetupAlreadyCompletedException extends AccountSetupException {

    private final UserType userType;

    public AccountSetupAlreadyCompletedException(UserType userType) {
        super("Account setup is already completed");
        this.userType = userType;
    }
}
