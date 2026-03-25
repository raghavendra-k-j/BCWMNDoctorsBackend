package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for resending OTP during account setup verification.
 * Unlike the init request, no identifier or delivery channel override is accepted —
 * the resend always uses the existing session's target and channel.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountSetupVerificationResendReq {

    /**
     * The active account setup session ID that was returned from init.
     */
    @NotBlank
    private String accountSetupId;

    /**
     * The step the client believes they are on.
     * Server validates this matches the computed current step to prevent out-of-order requests.
     * Must be PRIMARY_VERIFICATION or SECONDARY_VERIFICATION.
     */
    @NotNull
    private AccountSetupStep currentStep;
}
