package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

/**
 * Request to initiate phone verification process.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneVerificationInitReq {

    @NotBlank
    private String phone;

    @NotNull
    private VerificationIntent intent;

    /** Optional OTP channel. If not provided, will use default from policy. */
    private PhoneOtpChannel channel;
}
