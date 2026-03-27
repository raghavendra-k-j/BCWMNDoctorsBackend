package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.LoginRes;

/**
 * Wrapper around {@link AccountSetupState} to allow for future extensibility without breaking existing clients.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AccountSetupStateRes {
    private AccountSetupState accountSetupState;
    private LoginRes loginRes;
}
