package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;

/**
 * Request to initiate email verification process.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmailVerificationInitReq {

    @TrimmedSize(min = EntityConst.EMAIL_MIN_LEN, max = EntityConst.EMAIL_MAX_LEN)
    @Email
    private String email;

    @NotNull
    private VerificationIntent intent;
}
