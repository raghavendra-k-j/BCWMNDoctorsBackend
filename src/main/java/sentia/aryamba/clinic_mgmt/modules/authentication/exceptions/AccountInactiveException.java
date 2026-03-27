package sentia.aryamba.clinic_mgmt.modules.authentication.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;

/**
 * Thrown when an account is inactive.
 */
public class AccountInactiveException extends AuthException {

    @Getter
    private final UserEntity userEntity;

    public AccountInactiveException(UserEntity userEntity) {
        super("Account is inactive.");
        this.userEntity = userEntity;
    }
}
