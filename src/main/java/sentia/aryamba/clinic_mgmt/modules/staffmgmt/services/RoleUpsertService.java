package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.commons.models.UpdateActivatableReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.RoleConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetail;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UpsertRoleReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleUpsertService {

    private final RoleRepo roleRepo;
    private final StaffAccessService staffAccessService;
    private final AuditHelperService auditHelperService;
    private final AppMessageSource ms;
    private final RoleHelperService roleHelperService;
    private final RolePermissionRepo rolePermissionRepo;

    @Transactional
    public RoleDetail createRole(CurrentStaff actor, UpsertRoleReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();

        // Do Create
        ResEither<HttpError, RoleEntity> createEither = doCreateRole(actor, req);
        if (createEither.isError()) {
            throw HttpException.fromError(ms.get(MRoleMgmt.create_role_failed_title), createEither.getError());
        }

        // Build and Return Role Detail
        RoleEntity createdRole = createEither.getValue();
        return roleHelperService.buildRoleDetail(createdRole);
    }

    @Transactional
    public RoleDetail updateRole(CurrentStaff actor, UpsertRoleReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));

        // Do Update
        ResEither<HttpError, RoleEntity> updateEither = doUpdateRole(actor, req);
        if (updateEither.isError()) {
            throw HttpException.fromError(ms.get(MRoleMgmt.update_role_failed_title), updateEither.getError());
        }

        // Build and Return Role Detail
        RoleEntity updatedRole = updateEither.getValue();
        return roleHelperService.buildRoleDetail(updatedRole);
    }

    @Transactional
    public RoleDetail updateActiveStatus(CurrentStaff actor, UpdateActivatableReq req) {
        // Basic Validation
        staffAccessService.ensureAuthorized(actor);
        if (req == null) throw HttpException.requestBodyRequired();
        if (req.getId() == null) throw HttpException.badRequest(ms.get(MError.field_required, "id"));
        if (req.getIsActive() == null) throw HttpException.badRequest(ms.get(MError.field_required, "isActive"));

        // Fetch Role
        RoleEntity role = roleRepo
                .findByFacilityIdAndBranchIdAndId(actor.getFacilityId(), actor.getBranchId(), req.getId())
                .orElseThrow(() -> HttpException.notFound(
                        ms.get(MRoleMgmt.role_not_found_title),
                        ms.get(MRoleMgmt.role_not_found_details)
                ));

        // Clone for Audit
        RoleEntity oldEntity = role.clone();

        // Check if status change is needed
        if (role.getIsActive() != null && role.getIsActive().equals(req.getIsActive())) {
            // No change needed, return current state
            return roleHelperService.buildRoleDetail(role);
        }

        // Update status
        LocalDateTime now = LocalDateTime.now();
        role.setIsActive(req.getIsActive());

        if (Boolean.TRUE.equals(req.getIsActive())) {
            // Activating the role
            role.setActivatedAt(now);
            role.setInactivatedAt(null);
            role.setInactivatedReason(null);
        } else {
            // Deactivating the role
            role.setInactivatedAt(now);
            role.setInactivatedReason(StringUtils.trimToNull(req.getInactivatedReason()));
            // Keep activatedAt as is
        }

//        role.setUpdater(actor.getId(), actor.getUsername());

        role.setUpdater(actor.getId());

        // Save
        RoleEntity updated = roleRepo.save(role);

        // Audit Changes
        auditHelperService.auditUpdates(updated, oldEntity, actor);

        return roleHelperService.buildRoleDetail(updated);
    }

    private ResEither<HttpError, RoleEntity> doCreateRole(CurrentStaff staff, UpsertRoleReq req) {
        // Validate Type
        if (req.getType() == null) {
            return ResEither.error(HttpError.badRequest(ms.get(MError.field_required, "type")));
        }

        // Validate Name
        String nameError = normalizeAndValidateName(req, req.getName());
        if (nameError != null) {
            return ResEither.error(HttpError.badRequest(nameError));
        }

        // Validate Description
        String descriptionError = normalizeAndValidateDescription(req, req.getDescription());
        if (descriptionError != null) {
            return ResEither.error(HttpError.badRequest(descriptionError));
        }

        // Uniqueness Check (facility + branch + name)
        boolean nameExists = roleRepo.existsByFacilityIdAndBranchIdAndName(
                staff.getFacilityId(), staff.getBranchId(), req.getName()
        );
        if (nameExists) {
            return ResEither.error(HttpError.conflict(ms.get(MRoleMgmt.upsert_role_name_already_exists_detail)));
        }

        // Setup Role Entity
        RoleEntity roleEntity = new RoleEntity();
        roleEntity.setFacilityId(staff.getFacilityId());
        roleEntity.setBranchId(staff.getBranchId());
        roleEntity.setType(req.getType());
        roleEntity.setIsDefault(Boolean.FALSE);
        roleEntity.setName(req.getName());
        roleEntity.setDescription(req.getDescription());
//        roleEntity.setCreatorAndUpdater(staff.getId(), staff.getUsername());
        roleEntity.setCreatorAndUpdater(staff.getId());


        // Save And Return
        RoleEntity saved = roleRepo.save(roleEntity);

        // Save Permissions
        if (req.getPermissionIds() != null && !req.getPermissionIds().isEmpty()) {
            for (String permissionId : req.getPermissionIds()) {
                RolePermissionEntity rp = new RolePermissionEntity();
                rp.setRoleId(saved.getId());
                rp.setPermissionId(permissionId);
                rolePermissionRepo.save(rp);
            }
        }

        return ResEither.value(saved);
    }

    private ResEither<HttpError, RoleEntity> doUpdateRole(CurrentStaff actor, UpsertRoleReq req) {
        // Fetch Existing Role
        RoleEntity role = roleRepo
                .findByFacilityIdAndBranchIdAndId(actor.getFacilityId(), actor.getBranchId(), req.getId())
                .orElse(null);

        if (role == null) {
            return ResEither.error(HttpError.notFound(ms.get(MRoleMgmt.role_not_found_title, MRoleMgmt.role_not_found_details)));
        }

        // Clone for Audit
        RoleEntity oldEntity = role.clone();

        // Validate Name
        String nameError = normalizeAndValidateName(req, req.getName());
        if (nameError != null) {
            return ResEither.error(HttpError.badRequest(nameError));
        }

        // Validate Description
        String descriptionError = normalizeAndValidateDescription(req, req.getDescription());
        if (descriptionError != null) {
            return ResEither.error(HttpError.badRequest(descriptionError));
        }

        // Uniqueness Check excluding current id
        boolean nameExists = roleRepo.existsByFacilityIdAndBranchIdAndNameAndIdNot(
                actor.getFacilityId(), actor.getBranchId(), req.getName(), req.getId()
        );
        if (nameExists) {
            return ResEither.error(HttpError.conflict(ms.get(MRoleMgmt.upsert_role_name_already_exists_detail)));
        }

        // Update Role Entity
        role.setName(req.getName());
        role.setDescription(req.getDescription());
//        role.setUpdater(actor.getId(), actor.getUsername());
        role.setUpdater(actor.getId());

        // Save
        RoleEntity roleEntity = roleRepo.save(role);

        // Update Permissions
        updateRolePermissions(roleEntity.getId(), req.getPermissionIds());

        // Audit Changes
        auditHelperService.auditUpdates(roleEntity, oldEntity, actor);
        return ResEither.value(roleEntity);
    }

    private String normalizeAndValidateName(UpsertRoleReq req, String name) {
        req.setName(StringUtils.trimToNull(name));
        if (req.getName() == null) {
            return ms.get(MError.field_required, "name");
        }
        if (req.getName().length() > RoleConst.NAME_MAX_LEN) {
            return ms.get(MError.field_length_exceeded, "name", RoleConst.NAME_MAX_LEN);
        }
        return null;
    }

    private String normalizeAndValidateDescription(UpsertRoleReq req, String description) {
        req.setDescription(StringUtils.trimToNull(description));
        if (req.getDescription() != null && req.getDescription().length() > RoleConst.DESCRIPTION_MAX_LEN) {
            return ms.get(MError.field_length_exceeded, "description", RoleConst.DESCRIPTION_MAX_LEN);
        }
        return null;
    }

    private void updateRolePermissions(Long roleId, Set<String> newPermissions) {
        List<RolePermissionEntity> existing = rolePermissionRepo.findByRoleId(roleId);
        Set<String> existingPerms = existing.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toSet());
        Set<String> newPerms = newPermissions != null ? newPermissions : Set.of();

        // Add new permissions
        for (String perm : newPerms) {
            if (!existingPerms.contains(perm)) {
                RolePermissionEntity rp = new RolePermissionEntity();
                rp.setRoleId(roleId);
                rp.setPermissionId(perm);
                rolePermissionRepo.save(rp);
            }
        }

        // Remove old permissions
        for (RolePermissionEntity rp : existing) {
            if (!newPerms.contains(rp.getPermissionId())) {
                rolePermissionRepo.delete(rp);
            }
        }
    }
}