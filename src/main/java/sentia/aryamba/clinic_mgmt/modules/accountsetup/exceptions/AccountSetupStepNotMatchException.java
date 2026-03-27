package sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;

import java.util.List;

/**
 * Thrown when the computed account setup step differs from expected.
 * Carries both computed and expected steps for debugging and response mapping.
 */
@Getter
public class AccountSetupStepNotMatchException extends AccountSetupException {

    private final AccountSetupStep computedStep;
    private final List<AccountSetupStep> exceptedSteps;

    public AccountSetupStepNotMatchException(AccountSetupStep computedStep, AccountSetupStep exceptedStep) {
        super(
                String.format(
                        "Account setup step mismatch: computedStep=%s, expectedStep=%s",
                        computedStep,
                        exceptedStep
                )
        );
        this.computedStep = computedStep;
        this.exceptedSteps = List.of(exceptedStep);
    }

    public AccountSetupStepNotMatchException(AccountSetupStep computedStep, List<AccountSetupStep> exceptedSteps) {
        super(
                String.format(
                        "Account setup step mismatch: computedStep=%s, expectedSteps=%s",
                        computedStep,
                        exceptedSteps
                )
        );
        this.computedStep = computedStep;
        this.exceptedSteps = exceptedSteps;
    }
}
