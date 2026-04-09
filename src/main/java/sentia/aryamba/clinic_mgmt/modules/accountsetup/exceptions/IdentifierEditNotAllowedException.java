package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;

/**
 * Thrown when tenant policy does not allow editing an existing secondary
 * verification identifier during account setup.
 */
@Getter
public class IdentifierEditNotAllowedException extends AccountSetupException {

    private final VerificationMode verificationMode;

    public IdentifierEditNotAllowedException(VerificationMode verificationMode) {
        super(String.format("%s identifier editing is not allowed", verificationMode));
        this.verificationMode = verificationMode;
    }
}
