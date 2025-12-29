package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

/**
 * Request to resend OTP for an existing verification.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResendVerificationOtpReq {

    @NotNull
    private Long verificationId;

    /** Optional: switch to a different phone channel (SMS/WHATSAPP) on resend. */
    private PhoneOtpChannel newChannel;
}
