package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Request to initiate phone verification for a logged-in user.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InitiatePhoneVerificationReq {

    @NotNull(message = "Facility ID is required")
    private Long facilityId;

    @NotNull(message = "User type is required")
    private UserType userType;

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "OTP channel is required")
    private PhoneOtpChannel channel;
}
