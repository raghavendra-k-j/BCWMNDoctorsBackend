package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Exception thrown when a user (staff, patient, or doctor) is not found during account setup.
 */
@Getter
public class AccountSetupUserNotFoundException extends AccountSetupException {

    private final UserType userType;
    private final String identifier;

    public AccountSetupUserNotFoundException(UserType userType, String identifier) {
        super(String.format("%s with identifier '%s' not found", userType, identifier));
        this.userType = userType;
        this.identifier = identifier;
    }
}
