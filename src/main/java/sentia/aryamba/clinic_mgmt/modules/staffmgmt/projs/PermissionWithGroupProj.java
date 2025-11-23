package sentia.aryamba.clinic_mgmt.modules.staffmgmt.projs;

import java.util.LinkedHashSet;

/**
 * Projection to hold the result of permission
 */
public record PermissionWithGroupProj(
        String groupId,
        String groupName,
        Integer groupDisplayOrder,
        String permissionId,
        String permissionName,
        String permissionDescription,
        LinkedHashSet<String> implicitIds,
        Integer permissionDisplayOrder
) {
}
