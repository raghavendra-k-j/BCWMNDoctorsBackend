package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.seed;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Root DTO for permission seed data loaded from JSON.
 */
@Data
public class PermissionSeedData {
    private List<PermissionGroupSeed> permissionGroups;
    private List<PermissionSeed> permissions;
    private Map<String, Object> roleTypePermissions;
}
