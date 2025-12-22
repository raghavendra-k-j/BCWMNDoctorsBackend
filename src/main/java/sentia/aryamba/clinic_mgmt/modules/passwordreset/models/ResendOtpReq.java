package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

/**
 * Request to resend an OTP for an existing password reset.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResendOtpReq {

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    @NotNull(message = "Reset ID is required")
    private Long resetId;

    /**
     * Optional: Change the delivery channel for the resent OTP.
     * If not provided, uses the same channel as the original request.
     */
    private PhoneOtpChannel newChannel;
}
