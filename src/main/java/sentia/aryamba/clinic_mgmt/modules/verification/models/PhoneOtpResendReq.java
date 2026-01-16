package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

/**
 * Request to resend OTP for an existing phone verification session.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneOtpResendReq {

    @NotBlank
    private String actionId;

    /** Optional: change OTP channel for resend. */
    private PhoneOtpChannel channel;
}
