package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.verification.models.PhoneOtpChannel;

/**
 * Request to initiate a password reset. Provide either email or phone.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InitiateResetReq {

    @NotNull
    private Long facilityId;

    @NotNull
    private UserType userType;

    @Email
    private String email;

    private String phone;

    private PhoneOtpChannel phoneOtpChannel;
}
