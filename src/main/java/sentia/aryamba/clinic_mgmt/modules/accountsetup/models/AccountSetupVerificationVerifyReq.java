package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request DTO for verifying OTP during account setup.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountSetupVerificationVerifyReq {

    /**
     * The active account setup session ID that was returned from init.
     */
    @NotBlank
    private String accountSetupId;

    /**
     * The step the client believes they are on.
     * Server validates this matches the computed current step.
     */
    @NotNull
    private AccountSetupStep currentStep;

    /**
     * The 6-digit OTP code submitted by the user.
     */
    @NotBlank
    private String otpCode;
}
