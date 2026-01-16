package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmailVerificationPolicy {

    /**
     * Email verification is enabled or not, If not enabled, email verification step is not shown to user
     */
    private Boolean enabled;

    /**
     * Email verification is required or not, If not required, user can skip email verification
     */
    private Boolean required;

    /**
     * Length of the OTP to be generated for email verification
     */
    private int otpLength;
}
