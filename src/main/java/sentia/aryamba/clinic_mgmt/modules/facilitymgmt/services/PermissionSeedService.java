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
 * Logic Flow:
 * 1. Upsert Groups (Ensure containers exist)
 * 2. Sync Permissions (Insert new, Delete orphaned) -> Frees up old groups
 * 3. Sync Role-Permissions (Update mappings)
 * 4. Cleanup Groups (Delete empty/orphaned groups)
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

        // Step 1: Upsert Groups (Create/Update only, do not delete yet)
        SyncStats groupStats = upsertPermissionGroups(seedData.getPermissionGroups());

        // Step 2: Sync Permissions (Insert/Update AND Delete orphaned permissions)
        // This effectively removes the "relation" to the old groups.
        SyncStats permStats = syncPermissions(seedData.getPermissions());

        // Step 3: Sync Role Mappings
        SyncStats rolePermStats = syncRoleTypePermissions(seedData.getRoleTypePermissions());

        // Step 4: Cleanup Groups (Delete only orphaned groups)
        // Now that permissions are gone, these groups will be empty and deletable.
        int removedGroups = cleanupOrphanedGroups(seedData.getPermissionGroups());
        groupStats.removed = removedGroups;

        log.info("Permission seeding completed successfully");
        log.info("Groups: {} inserted, {} updated, {} removed",
                groupStats.inserted, groupStats.updated, groupStats.removed);
        log.info("Permissions: {} inserted, {} updated, {} removed",
                permStats.inserted, permStats.updated, permStats.removed);
        log.info("Role-Type Permissions: {} inserted, {} unchanged, {} removed",
                rolePermStats.inserted, rolePermStats.updated, rolePermStats.removed);
    }

    // region Load and Validate (Unchanged)

    private PermissionSeedData loadSeedData() {
        try {
            File seedFile = new File(SEED_FILE_PATH);
            if (!seedFile.exists()) {
                log.error("Seed file not found at: {}", seedFile.getAbsolutePath());
                return null;
            }
            return objectMapper.readValue(seedFile, PermissionSeedData.class);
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

        for (PermissionSeed perm : data.getPermissions()) {
            if (!groupIds.contains(perm.getGroupId())) {
                errors.add(String.format("Permission '%s' references unknown group '%s'",
                        perm.getId(), perm.getGroupId()));
            }
            for (String requiredId : perm.getRequires()) {
                if (!permissionIds.contains(requiredId)) {
                    errors.add(String.format("Permission '%s' requires unknown permission '%s'",
                            perm.getId(), requiredId));
                }
            }
        }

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
    }

    // endregion

    // region Sync Methods

    /**
     * Step 1: Ensure all groups in JSON exist in DB.
     */
    private SyncStats upsertPermissionGroups(List<PermissionGroupSeed> seedGroups) {
        SyncStats stats = new SyncStats();
        Map<String, PermissionGroupEntity> existingGroups = permissionGroupRepo.findAll().stream()
                .collect(Collectors.toMap(PermissionGroupEntity::getPermissionGroupId, Function.identity()));

        for (PermissionGroupSeed seed : seedGroups) {
            PermissionGroupEntity existing = existingGroups.get(seed.getId());
            if (existing == null) {
                PermissionGroupEntity newGroup = new PermissionGroupEntity(
                        seed.getId(), seed.getName(), seed.getDisplayOrder());
                permissionGroupRepo.save(newGroup);
                stats.inserted++;
            } else {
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
                }
            }
        }
        return stats;
    }

    /**
     * Step 2: Sync Permissions.
     * Crucially, this deletes permissions NOT in the JSON.
     */
    private SyncStats syncPermissions(List<PermissionSeed> seedPermissions) {
        SyncStats stats = new SyncStats();
        Map<String, PermissionEntity> existingPerms = permissionRepo.findAll().stream()
                .collect(Collectors.toMap(PermissionEntity::getPermissionId, Function.identity()));

        Set<String> seedPermIds = new HashSet<>();

        for (PermissionSeed seed : seedPermissions) {
            seedPermIds.add(seed.getId());
            PermissionEntity existing = existingPerms.get(seed.getId());
            LinkedHashSet<String> requires = new LinkedHashSet<>(seed.getRequires());

            if (existing == null) {
                PermissionEntity newPerm = new PermissionEntity(
                        seed.getId(), seed.getName(), seed.getDescription(),
                        seed.getDisplayOrder(), seed.getGroupId(), requires
                );
                permissionRepo.save(newPerm);
                stats.inserted++;
            } else {
                boolean changed = false;
                if (!Objects.equals(existing.getName(), seed.getName())) { existing.setName(seed.getName()); changed = true; }
                if (!Objects.equals(existing.getDescription(), seed.getDescription())) { existing.setDescription(seed.getDescription()); changed = true; }
                if (!Objects.equals(existing.getDisplayOrder(), seed.getDisplayOrder())) { existing.setDisplayOrder(seed.getDisplayOrder()); changed = true; }
                if (!Objects.equals(existing.getPermissionGroupId(), seed.getGroupId())) { existing.setPermissionGroupId(seed.getGroupId()); changed = true; }
                if (!Objects.equals(existing.getImplicitIds(), requires)) { existing.setImplicitIds(requires); changed = true; }
                if (changed) {
                    permissionRepo.save(existing);
                    stats.updated++;
                }
            }
        }

        // Cleanup: Remove permissions not in JSON
        for (String existingId : existingPerms.keySet()) {
            if (!seedPermIds.contains(existingId)) {
                // 1. Remove references in mapping table first
                roleTypePermissionRepo.deleteByPermissionId(existingId);
                // 2. Remove the actual permission
                permissionRepo.deleteById(existingId);
                stats.removed++;
                log.debug("Removed orphaned permission: {}", existingId);
            }
        }

        return stats;
    }

    /**
     * Step 3: Sync Role Mappings.
     * Code Review: FIXED (Key Mismatch Bug)
     */
    private SyncStats syncRoleTypePermissions(Map<String, Object> roleTypePermissions) {
        SyncStats stats = new SyncStats();
        if (roleTypePermissions == null || roleTypePermissions.isEmpty()) return stats;

        Set<String> allPermIds = permissionRepo.findAll().stream()
                .map(PermissionEntity::getPermissionId)
                .collect(Collectors.toSet());

        List<RoleTypePermissionEntity> existingRolePerms = roleTypePermissionRepo.findAll();
        Map<String, Set<String>> existingByRole = new HashMap<>();

        // 1. Map existing DB permissions by Role Value ("admin", "doctor")
        for (RoleTypePermissionEntity rtp : existingRolePerms) {
            existingByRole
                    .computeIfAbsent(rtp.getRoleType().getValue(), k -> new HashSet<>())
                    .add(rtp.getPermissionId());
        }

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
                continue;
            }

            // FIX: Use getValue() here, NOT getName()
            String roleKey = roleType.getValue();
            expectedByRole.put(roleKey, expectedPermIds);

            // FIX: Use getValue() here as well
            Set<String> currentPerms = existingByRole.getOrDefault(roleKey, Collections.emptySet());

            // Insert missing
            for (String permId : expectedPermIds) {
                if (!currentPerms.contains(permId)) {
                    RoleTypePermissionEntity newRtp = new RoleTypePermissionEntity(null, roleType, permId);
                    roleTypePermissionRepo.save(newRtp);
                    stats.inserted++;
                } else {
                    stats.updated++;
                }
            }

            // Remove extra
            for (String permId : currentPerms) {
                if (!expectedPermIds.contains(permId)) {
                    roleTypePermissionRepo.deleteByRoleTypeAndPermissionId(roleType, permId);
                    stats.removed++;
                }
            }
        }

        // Cleanup roles entirely missing from JSON
        for (String roleValue : existingByRole.keySet()) {
            if (!expectedByRole.containsKey(roleValue)) {
                RoleType roleType = RoleType.requireFromValue(roleValue);
                roleTypePermissionRepo.deleteByRoleType(roleType);
                stats.removed += existingByRole.get(roleValue).size();
                log.debug("Removed all role-permission links for role: {}", roleValue);
            }
        }
        return stats;
    }

    /**
     * Step 4: Cleanup Groups.
     * This runs LAST, after permissions have been deleted.
     */
    private int cleanupOrphanedGroups(List<PermissionGroupSeed> seedGroups) {
        int removed = 0;
        Set<String> seedGroupIds = seedGroups.stream()
                .map(PermissionGroupSeed::getId)
                .collect(Collectors.toSet());

        List<PermissionGroupEntity> allGroups = permissionGroupRepo.findAll();

        for (PermissionGroupEntity existing : allGroups) {
            if (!seedGroupIds.contains(existing.getPermissionGroupId())) {
                // Double check safety
                long permCount = permissionRepo.countByPermissionGroupId(existing.getPermissionGroupId());
                if (permCount == 0) {
                    permissionGroupRepo.deleteById(existing.getPermissionGroupId());
                    removed++;
                    log.debug("Removed orphaned permission group: {}", existing.getPermissionGroupId());
                } else {
                    // This warning should conceptually never happen now
                    log.warn("Cannot remove group '{}': {} permissions still reference it",
                            existing.getPermissionGroupId(), permCount);
                }
            }
        }
        return removed;
    }

    // endregion

    private static class SyncStats {
        int inserted = 0;
        int updated = 0;
        int removed = 0;
    }
}