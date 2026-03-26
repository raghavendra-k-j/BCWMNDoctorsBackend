package sentia.aryamba.clinic_mgmt.modules.authentication.exceptions;

import lombok.Getter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;

/**
 * Thrown when a staff member's role is inactive.
 */
@Getter
public class AccountRoleInactiveException extends AuthException {
    private final UserEntity userEntity;
    private final RoleEntity roleEntity;

    public AccountRoleInactiveException(UserEntity userEntity, RoleEntity roleEntity) {
        super("Account role is inactive.");
        this.userEntity = userEntity;
        this.roleEntity = roleEntity;
    }

}
