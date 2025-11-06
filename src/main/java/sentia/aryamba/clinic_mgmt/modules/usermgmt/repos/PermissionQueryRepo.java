package sentia.aryamba.clinic_mgmt.modules.usermgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.usermgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.usermgmt.projs.PermissionQueryRow;

import java.util.List;

public interface PermissionQueryRepo {
    List<PermissionQueryRow> findPermissionRowsByRoleType(RoleType roleType);
}
