package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Current-state response model for account setup workflow.
 * Contains current step and optional verification step details.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupState {

    private String accountSetupId;
    private AccountSetupStep currentStep;
    private UserType userType;
    private String userId;

    /**
     * Verification payload associated with {@link #currentStep}.
     * Populated only when the resolved step is a verification-type step; otherwise null.
     */
    private VerificationStepState verificationStepState;
}
