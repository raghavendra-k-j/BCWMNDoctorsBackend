package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.seed.PermissionGroupSeed;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.seed.PermissionSeed;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.seed.PermissionSeedData;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.PermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.PermissionGroupEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleTypePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.PermissionGroupRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.PermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleTypePermissionRepo;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service to seed permissions from JSON configuration file.
 * <p>
 * Uses intelligent sync logic:
 * - Inserts new permissions/groups that don't exist
 * - Updates existing ones if they've changed
 * - Removes only orphaned data (no longer in JSON)
 * - Preserves all user-role-permission assignments
 * <p>
 * Team members can add new permissions by editing the seed/permissions-seed.json file.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PermissionSeedService {

    private final PermissionGroupRepo permissionGroupRepo;
    private final PermissionRepo permissionRepo;
    private final RoleTypePermissionRepo roleTypePermissionRepo;
    private final ObjectMapper objectMapper;

    private static final String SEED_FILE_PATH = "seed/permissions-seed.json";

    @Transactional
    public void seedPermissions() {
        log.info("Starting intelligent permission seeding from {}...", SEED_FILE_PATH);

        PermissionSeedData seedData = loadSeedData();
        if (seedData == null) {
            log.error("Failed to load seed data. Aborting permission seeding.");
            return;
        }

        validateSeedData(seedData);

        // Sync data intelligently (upsert + orphan cleanup)
        SyncStats groupStats = syncPermissionGroups(seedData.getPermissionGroups());
        SyncStats permStats = syncPermissions(seedData.getPermissions());
        SyncStats rolePermStats = syncRoleTypePermissions(seedData.getRoleTypePermissions());

        log.info("Permission seeding completed successfully");
        log.info("Groups: {} inserted, {} updated, {} removed",
                groupStats.inserted, groupStats.updated, groupStats.removed);
        log.info("Permissions: {} inserted, {} updated, {} removed",
                permStats.inserted, permStats.updated, permStats.removed);
        log.info("Role-Type Permissions: {} inserted, {} unchanged, {} removed",
                rolePermStats.inserted, rolePermStats.updated, rolePermStats.removed);
    }

    // region Load and Validate

    private PermissionSeedData loadSeedData() {
        try {
            File seedFile = new File(SEED_FILE_PATH);
            if (!seedFile.exists()) {
                log.error("Seed file not found at: {}", seedFile.getAbsolutePath());
                return null;
            }
            PermissionSeedData data = objectMapper.readValue(seedFile, PermissionSeedData.class);
            log.info("Loaded seed data: {} groups, {} permissions",
                    data.getPermissionGroups().size(),
                    data.getPermissions().size());
            return data;
        } catch (IOException e) {
            log.error("Failed to parse seed file: {}", e.getMessage(), e);
            return null;
        }
    }

    private void validateSeedData(PermissionSeedData data) {
        Set<String> groupIds = data.getPermissionGroups().stream()
                .map(PermissionGroupSeed::getId)
                .collect(Collectors.toSet());

        Set<String> permissionIds = data.getPermissions().stream()
                .map(PermissionSeed::getId)
                .collect(Collectors.toSet());

        List<String> errors = new ArrayList<>();

        // Validate permission group references
        for (PermissionSeed perm : data.getPermissions()) {
            if (!groupIds.contains(perm.getGroupId())) {
                errors.add(String.format("Permission '%s' references unknown group '%s'",
                        perm.getId(), perm.getGroupId()));
            }

            // Validate 'requires' references
            for (String requiredId : perm.getRequires()) {
                if (!permissionIds.contains(requiredId)) {
                    errors.add(String.format("Permission '%s' requires unknown permission '%s'",
                            perm.getId(), requiredId));
                }
            }
        }

        // Validate role type permissions
        if (data.getRoleTypePermissions() != null) {
            for (Map.Entry<String, Object> entry : data.getRoleTypePermissions().entrySet()) {
                String roleTypeName = entry.getKey();

                try {
                    RoleType.requireFromValue(roleTypeName);
                } catch (IllegalArgumentException e) {
                    errors.add(String.format("Unknown role type: '%s'", roleTypeName));
                    continue;
                }

                Object value = entry.getValue();
                if (value instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<String> perms = (List<String>) value;
                    for (String permId : perms) {
                        if (!permissionIds.contains(permId)) {
                            errors.add(String.format("Role '%s' references unknown permission '%s'",
                                    roleTypeName, permId));
                        }
                    }
                }
            }
        }

        if (!errors.isEmpty()) {
            log.error("Validation errors in seed data:");
            errors.forEach(error -> log.error("  - {}", error));
            throw new IllegalStateException("Invalid seed data: " + errors.size() + " error(s) found");
        }

        log.info("Seed data validation passed");
    }

    // endregion

    // region Sync Methods

    private SyncStats syncPermissionGroups(List<PermissionGroupSeed> seedGroups) {
        SyncStats stats = new SyncStats();

        // Get existing groups as map
        Map<String, PermissionGroupEntity> existingGroups = permissionGroupRepo.findAll().stream()
                .collect(Collectors.toMap(PermissionGroupEntity::getPermissionGroupId, Function.identity()));

        Set<String> seedGroupIds = new HashSet<>();

        for (PermissionGroupSeed seed : seedGroups) {
            seedGroupIds.add(seed.getId());

            PermissionGroupEntity existing = existingGroups.get(seed.getId());
            if (existing == null) {
                // Insert new group
                PermissionGroupEntity newGroup = new PermissionGroupEntity(
                        seed.getId(), seed.getName(), seed.getDisplayOrder());
                permissionGroupRepo.save(newGroup);
                stats.inserted++;
                log.debug("Inserted permission group: {}", seed.getId());
            } else {
                // Update if changed
                boolean changed = false;
                if (!Objects.equals(existing.getName(), seed.getName())) {
                    existing.setName(seed.getName());
                    changed = true;
                }
                if (!Objects.equals(existing.getDisplayOrder(), seed.getDisplayOrder())) {
                    existing.setDisplayOrder(seed.getDisplayOrder());
                    changed = true;
                }
                if (changed) {
                    permissionGroupRepo.save(existing);
                    stats.updated++;
                    log.debug("Updated permission group: {}", seed.getId());
                }
            }
        }

        // Remove orphaned groups (not in seed data)
        for (String existingId : existingGroups.keySet()) {
            if (!seedGroupIds.contains(existingId)) {
                // Check if any permissions reference this group
                long permCount = permissionRepo.countByPermissionGroupId(existingId);
                if (permCount == 0) {
                    permissionGroupRepo.deleteById(existingId);
                    stats.removed++;
                    log.debug("Removed orphaned permission group: {}", existingId);
                } else {
                    log.warn("Cannot remove group '{}': {} permissions still reference it",
                            existingId, permCount);
                }
            }
        }

        return stats;
    }

    private SyncStats syncPermissions(List<PermissionSeed> seedPermissions) {
        SyncStats stats = new SyncStats();

        // Get existing permissions as map
        Map<String, PermissionEntity> existingPerms = permissionRepo.findAll().stream()
                .collect(Collectors.toMap(PermissionEntity::getPermissionId, Function.identity()));

        Set<String> seedPermIds = new HashSet<>();

        for (PermissionSeed seed : seedPermissions) {
            seedPermIds.add(seed.getId());

            PermissionEntity existing = existingPerms.get(seed.getId());
            LinkedHashSet<String> requires = new LinkedHashSet<>(seed.getRequires());

            if (existing == null) {
                // Insert new permission
                PermissionEntity newPerm = new PermissionEntity(
                        seed.getId(),
                        seed.getName(),
                        seed.getDescription(),
                        seed.getDisplayOrder(),
                        seed.getGroupId(),
                        requires
                );
                permissionRepo.save(newPerm);
                stats.inserted++;
                log.debug("Inserted permission: {}", seed.getId());
            } else {
                // Update if changed
                boolean changed = false;
                if (!Objects.equals(existing.getName(), seed.getName())) {
                    existing.setName(seed.getName());
                    changed = true;
                }
                if (!Objects.equals(existing.getDescription(), seed.getDescription())) {
                    existing.setDescription(seed.getDescription());
                    changed = true;
                }
                if (!Objects.equals(existing.getDisplayOrder(), seed.getDisplayOrder())) {
                    existing.setDisplayOrder(seed.getDisplayOrder());
                    changed = true;
                }
                if (!Objects.equals(existing.getPermissionGroupId(), seed.getGroupId())) {
                    existing.setPermissionGroupId(seed.getGroupId());
                    changed = true;
                }
                if (!Objects.equals(existing.getImplicitIds(), requires)) {
                    existing.setImplicitIds(requires);
                    changed = true;
                }
                if (changed) {
                    permissionRepo.save(existing);
                    stats.updated++;
                    log.debug("Updated permission: {}", seed.getId());
                }
            }
        }

        // Remove orphaned permissions (not in seed data)
        for (String existingId : existingPerms.keySet()) {
            if (!seedPermIds.contains(existingId)) {
                // First remove role-type-permission links
                roleTypePermissionRepo.deleteByPermissionId(existingId);
                // Then remove the permission
                permissionRepo.deleteById(existingId);
                stats.removed++;
                log.debug("Removed orphaned permission: {}", existingId);
            }
        }

        return stats;
    }

    private SyncStats syncRoleTypePermissions(Map<String, Object> roleTypePermissions) {
        SyncStats stats = new SyncStats();

        if (roleTypePermissions == null || roleTypePermissions.isEmpty()) {
            log.warn("No role type permissions defined in seed data");
            return stats;
        }

        // Get all permission IDs
        Set<String> allPermIds = permissionRepo.findAll().stream()
                .map(PermissionEntity::getPermissionId)
                .collect(Collectors.toSet());

        // Get existing role-type permissions
        List<RoleTypePermissionEntity> existingRolePerms = roleTypePermissionRepo.findAll();
        Map<String, Set<String>> existingByRole = new HashMap<>();
        for (RoleTypePermissionEntity rtp : existingRolePerms) {
            existingByRole
                    .computeIfAbsent(rtp.getRoleType().getValue(), k -> new HashSet<>())
                    .add(rtp.getPermissionId());
        }

        // Track what should exist after sync
        Map<String, Set<String>> expectedByRole = new HashMap<>();

        for (Map.Entry<String, Object> entry : roleTypePermissions.entrySet()) {
            RoleType roleType = RoleType.requireFromValue(entry.getKey());
            Object value = entry.getValue();

            Set<String> expectedPermIds;
            if ("all".equals(value)) {
                expectedPermIds = new HashSet<>(allPermIds);
            } else if (value instanceof List) {
                @SuppressWarnings("unchecked")
                List<String> specificPerms = (List<String>) value;
                expectedPermIds = new HashSet<>(specificPerms);
            } else {
                log.warn("Invalid permission value for role '{}': {}", roleType, value);
                continue;
            }

            expectedByRole.put(roleType.getName(), expectedPermIds);

            Set<String> currentPerms = existingByRole.getOrDefault(roleType.getName(), Collections.emptySet());

            // Add missing permissions
            for (String permId : expectedPermIds) {
                if (!currentPerms.contains(permId)) {
                    RoleTypePermissionEntity newRtp = new RoleTypePermissionEntity(null, roleType, permId);
                    roleTypePermissionRepo.save(newRtp);
                    stats.inserted++;
                } else {
                    stats.updated++; // Count as unchanged
                }
            }

            // Remove extra permissions for this role
            for (String permId : currentPerms) {
                if (!expectedPermIds.contains(permId)) {
                    roleTypePermissionRepo.deleteByRoleTypeAndPermissionId(roleType, permId);
                    stats.removed++;
                    log.debug("Removed role-permission link: {} -> {}", roleType, permId);
                }
            }
        }

        // Remove permissions for roles not in seed data
        for (String roleName : existingByRole.keySet()) {
            if (!expectedByRole.containsKey(roleName)) {
                RoleType roleType = RoleType.requireFromValue(roleName);
                roleTypePermissionRepo.deleteByRoleType(roleType);
                stats.removed += existingByRole.get(roleName).size();
                log.debug("Removed all role-permission links for role: {}", roleName);
            }
        }

        return stats;
    }

    // endregion

    // region Helper Classes

    private static class SyncStats {
        int inserted = 0;
        int updated = 0;
        int removed = 0;
    }

    // endregion
}
