package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PhoneOtpChannel;

/**
 * Request to initiate email or phone verification.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InitiateVerificationReq {

    @NotNull
    private VerificationIntent intent;

    @Email
    @TrimmedSize(min = EntityConst.EMAIL_MIN_LEN, max = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @TrimmedSize(min = EntityConst.PHONE_MIN_LEN, max = EntityConst.PHONE_MAX_LEN)
    private String phone;

    private PhoneOtpChannel phoneOtpChannel;
}