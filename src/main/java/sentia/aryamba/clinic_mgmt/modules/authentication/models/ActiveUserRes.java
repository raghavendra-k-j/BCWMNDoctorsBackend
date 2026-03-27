package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;

/**
 * Dto for representing the active user with role
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ActiveUserRes {

    private UserEntity userEntity;

    /**
     * Only available for staffs.
     * For patients, this will be null
     */
    private RoleEntity roleEntity;
}
