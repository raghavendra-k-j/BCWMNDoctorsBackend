package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.verification.models.OtpChannel;

/**
 * Request to resend an OTP for an existing password reset verification.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResendOtpReq {

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    @NotNull(message = "Verification ID is required")
    private Long verificationId;

    /**
     * Optional: Change the delivery channel for the resent OTP.
     * If not provided, uses the same channel as the original request.
     */
    private OtpChannel newChannel;
}
