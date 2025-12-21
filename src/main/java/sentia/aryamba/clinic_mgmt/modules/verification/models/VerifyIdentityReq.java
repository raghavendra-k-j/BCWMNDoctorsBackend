package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Request to verify an identity (email/phone) OTP.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerifyIdentityReq {

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    @NotNull(message = "Verification ID is required")
    private Long verificationId;

    @NotBlank(message = "OTP code is required")
    private String code;

    @NotNull(message = "User type is required")
    private UserType userType;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull
    @Min(1)
    @Max(10)
    private Integer maxAttempts;
}
