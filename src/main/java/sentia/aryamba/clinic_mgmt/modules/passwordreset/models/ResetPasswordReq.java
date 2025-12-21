package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request to reset the password after OTP verification.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResetPasswordReq {

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    @NotNull(message = "Verification ID is required")
    private Long verificationId;

    @NotBlank(message = "New password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String newPassword;
}
