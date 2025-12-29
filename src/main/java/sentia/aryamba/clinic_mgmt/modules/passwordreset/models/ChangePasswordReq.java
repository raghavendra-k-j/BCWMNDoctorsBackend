package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;

@Getter
@Setter
public class ChangePasswordReq {

    private String currentPassword;

    @TrimmedSize(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String newPassword;
}
