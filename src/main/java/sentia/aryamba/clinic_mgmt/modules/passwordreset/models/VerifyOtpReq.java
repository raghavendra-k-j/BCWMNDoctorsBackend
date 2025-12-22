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

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    @NotNull(message = "Reset ID is required")
    private Long resetId;

    @NotBlank(message = "OTP code is required")
    private String code;
}
