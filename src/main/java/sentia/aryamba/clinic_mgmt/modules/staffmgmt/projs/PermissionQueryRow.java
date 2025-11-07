package sentia.aryamba.clinic_mgmt.modules.staffmgmt.projs;

import java.util.LinkedHashSet;

public record PermissionQueryRow(
        String groupId,
        String groupName,
        Integer groupOrder,
        String permId,
        String permName,
        String permDesc,
        LinkedHashSet<String> implicitIds,
        Integer permOrder
) {
}
