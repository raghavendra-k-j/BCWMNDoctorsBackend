package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.Permission;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.PermissionGroup;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.projs.PermissionQueryRow;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.PermissionQueryRepo;

import java.util.*;

@Service
@RequiredArgsConstructor
public class PermissionGroupQueryService {

    private final PermissionQueryRepo permissionQueryRepo;

    @Transactional(readOnly = true)
    public List<PermissionGroup> getPermissionGroups(RoleType roleType) {
        List<PermissionQueryRow> rows = fetchPermissionRows(roleType);
        return organizePermissionGroups(rows);
    }

    @Transactional(readOnly = true)
    public List<PermissionQueryRow> fetchPermissionRows(RoleType roleType) {
        return permissionQueryRepo.findPermissionRowsByRoleType(roleType);
    }


    public List<PermissionGroup> organizePermissionGroups(List<PermissionQueryRow> rows) {
        if (rows == null || rows.isEmpty()) return List.of();
        Map<String, PermissionGroup> byGroup = new LinkedHashMap<>();
        for (PermissionQueryRow r : rows) {
            PermissionGroup group = byGroup.computeIfAbsent(
                    r.groupId(),
                    id -> new PermissionGroup(r.groupId(), r.groupName(), new ArrayList<>())
            );
            group.getPermissions().add(new Permission(
                    r.permId(),
                    r.permName(),
                    r.permDesc(),
                    r.implicitIds() == null ? new LinkedHashSet<>() : r.implicitIds()
            ));
        }
        return new ArrayList<>(byGroup.values());
    }
}
