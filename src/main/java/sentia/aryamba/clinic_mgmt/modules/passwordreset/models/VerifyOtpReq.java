package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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

    @NotNull(message = "Verification ID is required")
    private Long verificationId;

    @NotBlank(message = "OTP code is required")
    private String code;

    /**
     * Maximum verification attempts allowed.
     * Provided by the consumer based on facility configuration.
     */
    @NotNull
    @Min(1)
    @Max(10)
    private Integer maxAttempts;
}
