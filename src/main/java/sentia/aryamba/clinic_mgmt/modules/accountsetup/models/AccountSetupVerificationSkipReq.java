package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for skipping OTP verification during account setup.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountSetupVerificationSkipReq {

    /**
     * The active account setup session ID that was returned from init.
     */
    @NotBlank
    private String accountSetupId;

    /**
     * The step the client believes they are on.
     * Server validates this matches the computed current step.
     * Must be SECONDARY_VERIFICATION.
     */
    @NotNull
    private AccountSetupStep currentStep;
}
