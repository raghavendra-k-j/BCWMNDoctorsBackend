package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;

/**
 * Thrown when a supplied verification identifier does not match the expected
 * contact type for the current verification mode.
 */
@Getter
public class InvalidVerificationIdentifierException extends AccountSetupException {

    private final VerificationMode verificationMode;

    public InvalidVerificationIdentifierException(VerificationMode verificationMode) {
        super(String.format("Invalid identifier for %s verification", verificationMode));
        this.verificationMode = verificationMode;
    }
}
