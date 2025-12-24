package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

/**
 * Request to resend OTP for an existing password reset.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResendOtpReq {

    @NotNull
    private Long passwordResetId;

    /** Optional: switch to a different phone channel (SMS/WHATSAPP) on resend. */
    private PhoneOtpChannel newChannel;
}
