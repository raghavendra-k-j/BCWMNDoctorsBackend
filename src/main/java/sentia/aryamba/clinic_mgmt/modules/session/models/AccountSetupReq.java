package sentia.aryamba.clinic_mgmt.modules.session.models;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupReq {

    @NotNull
    private AccountSetupDataReq accountSetupDataReq;

    @NotNull
    @TrimmedSize(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String password;
}
