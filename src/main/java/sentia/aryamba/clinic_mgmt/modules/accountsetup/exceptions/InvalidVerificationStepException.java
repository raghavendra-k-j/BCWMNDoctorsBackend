package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;

/**
 * Thrown when an invalid verification step is provided in a request.
 * Indicates the step is not PRIMARY_VERIFICATION or SECONDARY_VERIFICATION.
 */
@Getter
public class InvalidVerificationStepException extends AccountSetupException {

    private final AccountSetupStep providedStep;

    public InvalidVerificationStepException(AccountSetupStep providedStep) {
        super(String.format("Invalid verification step: %s. Must be PRIMARY_VERIFICATION or SECONDARY_VERIFICATION", providedStep));
        this.providedStep = providedStep;
    }
}
