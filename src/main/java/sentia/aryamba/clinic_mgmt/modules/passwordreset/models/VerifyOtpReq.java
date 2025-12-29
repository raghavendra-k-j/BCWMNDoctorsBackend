package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request to verify an OTP code during password reset.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyOtpReq {

    @NotNull
    private Long passwordResetId;

    @NotBlank
    private String code;
}
