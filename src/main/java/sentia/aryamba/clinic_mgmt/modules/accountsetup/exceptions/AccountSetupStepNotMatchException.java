package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;

/**
 * Thrown when the computed account setup step differs from expected.
 * Carries both computed and expected steps for debugging and response mapping.
 */
@Getter
public class AccountSetupStepNotMatchException extends AccountSetupException {

    private final AccountSetupStep computedStep;
    private final AccountSetupStep expectedStep;

    public AccountSetupStepNotMatchException(AccountSetupStep computedStep, AccountSetupStep expectedStep) {
        super(
                String.format(
                        "Account setup step mismatch: computedStep=%s, expectedStep=%s",
                        computedStep,
                        expectedStep
                )
        );
        this.computedStep = computedStep;
        this.expectedStep = expectedStep;
    }
}
