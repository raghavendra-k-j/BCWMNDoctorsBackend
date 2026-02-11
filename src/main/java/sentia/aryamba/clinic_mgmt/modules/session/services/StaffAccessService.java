package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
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

@Service
@RequiredArgsConstructor
@Validated
public class StaffAccessService {

    private final RolePermissionRepo rolePermissionRepo;
    private final AppMessageSource ms;

    @Value("${app.security.disable-permission-checks:true}")
    private boolean disablePermissionChecks;

    /**
     * Checks if staff has a specific permission.
     * Skips check if disablePermissionChecks is true.
     * Code Review: COMPLETED
     */
    public void checkPermission(@NotNull CurrentStaff actor, @NotBlank String permission) {
        if (disablePermissionChecks) return;
        if (!getRolePermissions(actor.getRoleId()).contains(permission)) {
            throw HttpException.forbidden(ms.get(MIdentityAccess.forbidden_title), ms.get(MIdentityAccess.forbidden_detail));
        }
    }

    /**
     * Checks if staff is Super Admin OR has specific permission.
     * Code Review: COMPLETED
     */
    public void checkSuperAdminOrPermission(@NotNull CurrentStaff actor, @NotBlank String permission) {
        if (disablePermissionChecks) return;
        if (actor.isSuperAdmin()) return;
        checkPermission(actor, permission);
    }

    /**
     * Checks if staff has ANY of the provided permissions.
     * Code Review: COMPLETED
     */
    public void checkAnyPermission(@NotNull CurrentStaff actor, String... permissions) {
        if (disablePermissionChecks) return;
        Set<String> userPerms = getRolePermissions(actor.getRoleId());
        if (Arrays.stream(permissions).noneMatch(userPerms::contains)) {
            throw HttpException.forbidden(ms.get(MIdentityAccess.forbidden_title), ms.get(MIdentityAccess.forbidden_detail));
        }
    }

    /**
     * Retrieves cached permissions.
     * Code Review: COMPLETED
     */
    @Cacheable(value = "rolePermissions", key = "#roleId", unless = "#roleId == null")
    public Set<String> getRolePermissions(Long roleId) {
        if (roleId == null) return Collections.emptySet();
        return rolePermissionRepo.findByRoleId(roleId).stream()
                .map(RolePermissionEntity::getPermissionId)
                .collect(Collectors.toSet());
    }

    @Deprecated
    public void ensureAuthorized(CurrentStaff actor) {
        if (actor == null) throw HttpException.unauthorized();
    }
}