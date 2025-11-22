package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ChangeStaffPasswordReq {

    private String currentPassword;

    @NotBlank
    @Size(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String newPassword;

}