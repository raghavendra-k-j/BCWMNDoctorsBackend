package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;

/**
 * Thrown when the requested secondary verification identifier already belongs
 * to a different user in the same facility and user table.
 */
@Getter
public class IdentifierAlreadyInUseException extends AccountSetupException {

    private final VerificationMode verificationMode;

    public IdentifierAlreadyInUseException(VerificationMode verificationMode) {
        super(String.format("%s is already in use", verificationMode));
        this.verificationMode = verificationMode;
    }
}
