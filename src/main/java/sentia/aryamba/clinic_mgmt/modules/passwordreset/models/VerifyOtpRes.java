package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response after successful OTP verification during password reset.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOtpRes {

    /**
     * The verification ID to use for the final password reset step.
     */
    private Long verificationId;

    /**
     * Indicates the verification was successful.
     */
    private boolean success;
}
