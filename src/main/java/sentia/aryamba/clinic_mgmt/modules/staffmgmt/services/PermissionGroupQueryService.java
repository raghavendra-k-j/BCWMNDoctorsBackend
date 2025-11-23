package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.Permission;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.PermissionGroup;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.projs.PermissionWithGroupProj;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.PermissionRepo;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PermissionGroupQueryService {

    private final PermissionRepo permissionRepo;

    @Transactional(readOnly = true)
    public List<PermissionGroup> getPermissionGroups(RoleType roleType) {
        Map<String, PermissionGroup> groupsMap = new LinkedHashMap<>();
        List<PermissionWithGroupProj> rows = permissionRepo.findPermissionsWithGroup(roleType);

        for (PermissionWithGroupProj row : rows) {
            // Get existing group or create a new one
            PermissionGroup group = groupsMap.computeIfAbsent(row.groupId(), id -> new PermissionGroup(id, row.groupName(), new ArrayList<>()));

            // Map the row data to the Permission model
            Permission permission = new Permission(
                    row.permissionId(),
                    row.permissionName(),
                    row.permissionDescription(),
                    row.implicitIds() != null ? row.implicitIds() : new LinkedHashSet<>()
            );

            // 3. Add the permission to the group
            group.getPermissions().add(permission);
        }
        return new ArrayList<>(groupsMap.values());
    }
}