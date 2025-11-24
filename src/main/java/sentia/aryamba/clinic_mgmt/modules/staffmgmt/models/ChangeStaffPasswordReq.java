package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangeStaffPasswordReq {

    private String currentPassword;

    @NotBlank
    @TrimmedSize(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String newPassword;

}