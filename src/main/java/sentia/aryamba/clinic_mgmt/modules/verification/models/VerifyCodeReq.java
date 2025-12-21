package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request object for verifying an OTP code.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VerifyCodeReq {

    /**
     * Facility ID
     */
    @NotNull
    private Long facilityId;

    /**
     * Verification ID received from the verification service
     */
    @NotNull
    private Long verificationId;

    /**
     * OTP code to verify
     */
    @NotBlank
    private String code;

    /**
     * Maximum number of incorrect attempts allowed before the verification is failed.
     * This is provided by the consumer service based on facility configuration.
     */
    @NotNull
    @Min(1)
    @Max(10)
    private Integer maxAttempts;
}
