package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request to verify OTP for phone verification.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PhoneOtpVerifyReq {

    @NotBlank
    private String actionId;

    @NotBlank
    private String otp;
}
