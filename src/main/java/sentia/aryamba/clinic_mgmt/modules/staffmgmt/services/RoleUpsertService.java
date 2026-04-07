package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.PermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
public class RoleUpsertService {

    private final RoleRepo roleRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final RolePermissionRepo rolePermissionRepo;
    private final RoleHelperService roleHelperService;
    private final PermissionRepo permissionRepo;

    //#region Create Role
    @Transactional
    public RoleDetails createRole(@NotNull CurrentStaff actor, @NotNull @Valid RoleUpsertReq req) {
        // Check Permission
        staffAccessService.checkPermission(actor, Permissions.ROLE_CREATE);

        // Trim all string fields
        StringTrimmer.trimAllStringsToNull(req);

        // Do Create
        ResEither<HttpError, RoleEntity> createEither = doCreateRole(actor, req);
        if (createEither.isError()) {
            throw HttpException.fromError(ms.get(MRoleMgmt.create_role_failed_title), createEither.getError());
        }

        // Build and Return Role Detail
        RoleEntity createdRole = createEither.getValue();
        return roleHelperService.buildRoleDetails(createdRole);
    }

    private ResEither<HttpError, RoleEntity> doCreateRole(CurrentStaff staff, RoleUpsertReq req) {
        //TODO: Change scope after branch feature confirmation
        // Uniqueness Check (facility + branch + name)
        boolean nameExists = roleRepo.existsByFacilityIdAndName(staff.getFacilityId(), req.getName());
        if (nameExists) {
            return ResEither.error(HttpError.conflict(ms.get(MRoleMgmt.upsert_role_name_already_exists_detail)));
        }

        // Validate Permissions
        validatePermissionsExist(req.getPermissionIds());


        // Setup Role Entity
        RoleEntity roleEntity = new RoleEntity();
        roleEntity.setFacilityId(staff.getFacilityId());
        roleEntity.setType(req.getType());
        roleEntity.setName(req.getName());
        roleEntity.setDescription(req.getDescription());
        roleEntity.setIsSuperAdmin(false);
        roleEntity.setCreatedBy(staff.getId());
        roleEntity.setUpdatedBy(staff.getId());

        // Save And Return
        RoleEntity saved = roleRepo.save(roleEntity);

        // Save Permissions
        List<RolePermissionEntity> rolePermissions = new ArrayList<>();
        for (String permissionId : req.getPermissionIds()) {
            RolePermissionEntity rp = new RolePermissionEntity();
            rp.setRoleId(saved.getRoleId());
            rp.setPermissionId(permissionId);
            rolePermissions.add(rp);
        }
        rolePermissionRepo.saveAll(rolePermissions);

        return ResEither.value(saved);
    }
    //#endregion


    //#region Update Role
    @Transactional
    public RoleDetails updateRole(@NotNull CurrentStaff actor, @NotNull @Valid RoleUpsertReq req) {
        // Check Permission
        staffAccessService.checkPermission(actor, Permissions.ROLE_EDIT);

        // Trim all string fields
        StringTrimmer.trimAllStringsToNull(req);

        // Ensure roleId is present
        Assert.notNull(req.getRoleId(), "roleId must not be null");

        // Fetch the active role
        RoleEntity roleEntity = roleHelperService.findActiveInScopeByIdOrThrow(actor, req.getRoleId());

        // Do Update
        ResEither<HttpError, RoleEntity> updateEither = doUpdateRole(actor, req, roleEntity);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MRoleMgmt.update_role_failed_title), updateEither.getError());
        }

        // Build and Return Role Detail
        RoleEntity updatedRole = updateEither.getValue();
        return roleHelperService.buildRoleDetails(updatedRole);
    }


    private ResEither<HttpError, RoleEntity> doUpdateRole(CurrentStaff actor, RoleUpsertReq req, RoleEntity roleEntity) {
        // Clone for Audit
        RoleEntity oldEntity = roleEntity.clone();

        //TODO: Change scope after branch feature confirmation
        // Uniqueness Check excluding current id
        boolean nameExists = roleRepo.existsByFacilityIdAndNameAndRoleIdNot(actor.getFacilityId(), req.getName(), req.getRoleId());
        if (nameExists) {
            return ResEither.error(HttpError.conflict(ms.get(MRoleMgmt.upsert_role_name_already_exists_detail)));
        }

        // Validate Permissions
        validatePermissionsExist(req.getPermissionIds());

        // Update Role Entity
        roleEntity.setName(req.getName());
        roleEntity.setDescription(req.getDescription());
        roleEntity.setUpdatedBy(actor.getId());
        ;

        // Save Role Entity
        roleEntity = roleRepo.save(roleEntity);

        // Update Permissions
        updateRolePermissions(actor, roleEntity.getRoleId(), req.getPermissionIds());

        // Audit Changes
        auditHelperService.auditUpdates(roleEntity, oldEntity, actor);
        return ResEither.value(roleEntity);
    }


    /**
     * Updates the permissions associated with a role. adds new permissions and removes old ones as necessary.
     */
    private void updateRolePermissions(CurrentStaff actor, Long roleId, Set<String> newPermissions) {
        List<RolePermissionEntity> existingPermissionEntities = rolePermissionRepo.findByRoleId(roleId);
        Set<String> existingPermissionIds = existingPermissionEntities.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toSet());
        Set<String> newPerms = newPermissions != null ? newPermissions : Set.of();

        // Add new permissions
        List<RolePermissionEntity> permissionsToAdd = new ArrayList<>();
        for (String perm : newPerms) {
            if (!existingPermissionIds.contains(perm)) {
                RolePermissionEntity rp = new RolePermissionEntity();
                rp.setRoleId(roleId);
                rp.setPermissionId(perm);
                permissionsToAdd.add(rp);
            }
        }
        rolePermissionRepo.saveAll(permissionsToAdd);

        // Remove old permissions
        List<RolePermissionEntity> permissionsToRemove = new ArrayList<>();
        List<AuditReq> deletedAudits = new ArrayList<>();
        for (RolePermissionEntity rolePermissionEntity : existingPermissionEntities) {
            if (!newPerms.contains(rolePermissionEntity.getPermissionId())) {
                permissionsToRemove.add(rolePermissionEntity);

                // Audit Delete
                AuditReq auditReq = auditHelperService.prepareAuditDelete(rolePermissionEntity, actor);
                deletedAudits.add(auditReq);
            }
        }

        // Persist removals and audits
        rolePermissionRepo.deleteAll(permissionsToRemove);
        auditHelperService.doAuditBatch(deletedAudits);
    }


    private void validatePermissionsExist(Set<String> requestedPermissionIds) {
        if (CollectionUtils.isEmpty(requestedPermissionIds)) {
            return;
        }
        long countRequested = permissionRepo.countByPermissionIdIn(requestedPermissionIds);
        if (countRequested != requestedPermissionIds.size()) {
            throw HttpException.badRequest(ms.get(MError.fields_invalid_reasoned, "permissionIds", "One or more permission IDs are invalid"));
        }
    }
    //#endregion

    //#endregion


    //#region Deactivate Role
    @Transactional
    public RoleDetails deactivateRole(@NotNull CurrentStaff actor, @NotNull Long roleId, @NotNull @Valid DeactivateEntityReq req) {
        // Check Permission
        staffAccessService.checkPermission(actor, Permissions.ROLE_DEACTIVATE);
        StringTrimmer.trimAllStringsToNull(req);

        // Fetch the role
        RoleEntity roleEntity = roleHelperService.findInScopeByIdOrThrow(actor, roleId);

        // Prevent deactivation of superadmin roles
        if (Boolean.TRUE.equals(roleEntity.getIsSuperAdmin())) {
            throw HttpException.fromError(HttpError.badRequest(
                ms.get(MRoleMgmt.deactivate_role_failed_title),
                ms.get(MRoleMgmt.deactivate_role_super_admin_detail)));
        }

        // Check if status change is needed
        if (!Boolean.TRUE.equals(roleEntity.getIsActive())) {
            return roleHelperService.buildRoleDetails(roleEntity);
        }

        // Clone for Audit (before modification)
        RoleEntity oldEntity = roleEntity.clone();

        // Deactivate the role
        roleEntity.setIsActive(false);
        roleEntity.setInactivatedReason(req.getReason());
        roleEntity.setInactivatedAt(LocalDateTime.now());
        roleEntity.setUpdatedBy(actor.getId());
        ;

        // Save
        roleEntity = roleRepo.save(roleEntity);

        // Audit Changes
        auditHelperService.auditUpdates(roleEntity, oldEntity, actor);
        return roleHelperService.buildRoleDetails(roleEntity);
    }
    //#endregion


}