package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

/**
 * Request to reset the password after OTP verification.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordReq {

    @NotNull
    private Long passwordResetId;

    @NotBlank
    @Size(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String newPassword;
}
