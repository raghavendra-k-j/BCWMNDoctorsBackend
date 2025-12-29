package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request to verify an OTP code during verification.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOtpReq {

    @NotNull
    private Long verificationId;

    @NotBlank
    private String code;
}
