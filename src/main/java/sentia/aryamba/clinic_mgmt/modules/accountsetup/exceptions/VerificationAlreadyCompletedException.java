package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;

/**
 * Thrown when attempting to initiate or modify a verification step that's already completed.
 * Indicates the step has been successfully verified and cannot be modified.
 */
@Getter
public class VerificationAlreadyCompletedException extends AccountSetupException {

    private final AccountSetupStep step;

    public VerificationAlreadyCompletedException(AccountSetupStep step) {
        super(String.format("Verification step %s is already completed", step));
        this.step = step;
    }
}
