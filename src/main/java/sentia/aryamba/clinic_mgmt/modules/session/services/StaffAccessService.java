package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for managing staff authorization and permission checks.
 * Permission data is cached per role to minimize database queries.
 */
@Service
@RequiredArgsConstructor
@Validated
public class StaffAccessService {

    private final RolePermissionRepo rolePermissionRepo;
    private final AppMessageSource ms;

    /**
     * Ensures that a staff member is authenticated (non-null check only).
     *
     * @param actor the current staff member to verify
     * @throws HttpException if the actor is null (unauthorized)
     * @deprecated Use {@link #checkPermission(CurrentStaff, String)} or
     * {@link #checkAnyPermission(CurrentStaff, String...)} for permission-based authorization.
     */
    @Deprecated
    public void ensureAuthorized(CurrentStaff actor) {
        if (actor == null) {
            throw HttpException.unauthorized();
        }
    }

    /**
     * Checks if the staff member has a specific permission.
     *
     * @param actor      the current staff member to check
     * @param permission the permission identifier to verify
     * @throws HttpException            if unauthorized or lacks permission
     * @throws IllegalArgumentException if permission is null or empty
     */
    public void checkPermission(CurrentStaff actor, String permission) {
        if (actor == null) {
            throw HttpException.unauthorized();
        }
        if (permission == null || permission.trim().isEmpty()) {
            throw new IllegalArgumentException("Permission must be provided");
        }
        if (!staffHasPermission(actor, permission)) {
            throw HttpException.forbidden(ms.get(MIdentityAccess.forbidden_title), ms.get(MIdentityAccess.forbidden_detail));
        }
    }

    /**
     * Check if the staff member is a super admin or has a specific permission.
     * Code Review: COMPLETED
     */
    public void checkSuperAdminOrPermission(@NotNull CurrentStaff actor, @NotBlank String permission) {
        if (actor.isSuperAdmin()) {
            return;
        }
        if (!staffHasPermission(actor, permission)) {
            throw HttpException.forbidden(ms.get(MIdentityAccess.forbidden_title), ms.get(MIdentityAccess.forbidden_detail));
        }
    }


    /**
     * Checks if the staff member has at least one of the specified permissions.
     * More efficient than checking each permission individually.
     *
     * @param actor       the current staff member to check
     * @param permissions variable number of permission identifiers to check
     * @throws HttpException            if unauthorized or lacks all specified permissions
     * @throws IllegalArgumentException if permissions array is null or empty
     */
    public void checkAnyPermission(CurrentStaff actor, String... permissions) {
        if (actor == null) {
            throw HttpException.unauthorized();
        }

        if (permissions == null || permissions.length == 0) {
            throw new IllegalArgumentException("At least one permission must be provided");
        }

        if (actor.getRoleId() == null) {
            throw HttpException.forbidden(ms.get(MIdentityAccess.forbidden_title), ms.get(MIdentityAccess.forbidden_detail));
        }

        Set<String> rolePermissions = getRolePermissions(actor.getRoleId());
        Set<String> requestedPermissions = Arrays.stream(permissions).collect(Collectors.toSet());

        boolean hasAnyPermission = !Collections.disjoint(rolePermissions, requestedPermissions);

        if (!hasAnyPermission) {
            throw HttpException.forbidden(ms.get(MIdentityAccess.forbidden_title), ms.get(MIdentityAccess.forbidden_detail));
        }
    }

    /**
     * Checks if the staff member has all of the specified permissions.
     *
     * @param actor       the current staff member to check
     * @param permissions variable number of permission identifiers that must all be present
     * @throws HttpException            if unauthorized or lacks any specified permission
     * @throws IllegalArgumentException if permissions array is null or empty
     */
    public void checkAllPermissions(CurrentStaff actor, String... permissions) {
        if (actor == null) {
            throw HttpException.unauthorized();
        }

        if (permissions == null || permissions.length == 0) {
            throw new IllegalArgumentException("At least one permission must be provided");
        }

        if (actor.getRoleId() == null) {
            throw HttpException.forbidden(ms.get(MIdentityAccess.forbidden_title), ms.get(MIdentityAccess.forbidden_detail));
        }

        Set<String> rolePermissions = getRolePermissions(actor.getRoleId());

        boolean hasAllPermissions = Arrays.stream(permissions)
                .allMatch(rolePermissions::contains);

        if (!hasAllPermissions) {
            throw HttpException.forbidden(ms.get(MIdentityAccess.forbidden_title), ms.get(MIdentityAccess.forbidden_detail));
        }
    }

    /**
     * Internal helper to check if staff has a specific permission.
     */
    private boolean staffHasPermission(CurrentStaff actor, String permission) {
        if (actor.getRoleId() == null) {
            return false;
        }

        Set<String> rolePermissions = getRolePermissions(actor.getRoleId());
        return rolePermissions.contains(permission);
    }

    /**
     * Retrieves all permissions for a role. Results are cached.
     * Evict cache with @CacheEvict when role permissions are updated.
     *
     * @param roleId the role identifier
     * @return set of permission identifiers for the role
     */
    @Cacheable(value = "rolePermissions", key = "#roleId")
    public Set<String> getRolePermissions(Long roleId) {
        return rolePermissionRepo.findByRoleId(roleId)
                .stream()
                .map(RolePermissionEntity::getPermissionId)
                .collect(Collectors.toSet());
    }
}
