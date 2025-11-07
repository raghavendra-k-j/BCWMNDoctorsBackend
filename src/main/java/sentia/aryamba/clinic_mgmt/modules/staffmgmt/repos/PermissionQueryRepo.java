package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.projs.PermissionQueryRow;

import java.util.List;

public interface PermissionQueryRepo {
    List<PermissionQueryRow> findPermissionRowsByRoleType(RoleType roleType);
}
