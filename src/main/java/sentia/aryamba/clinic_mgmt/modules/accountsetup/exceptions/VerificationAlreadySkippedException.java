package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;

/**
 * Thrown when attempting to initiate or verify a step that has already been skipped.
 * Indicates the user has already chosen to skip this verification step.
 */
@Getter
public class VerificationAlreadySkippedException extends AccountSetupException {

    private final AccountSetupStep step;

    public VerificationAlreadySkippedException(AccountSetupStep step) {
        super(String.format("Verification step %s was already skipped", step));
        this.step = step;
    }
}
