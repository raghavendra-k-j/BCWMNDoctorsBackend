package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MRoleMgmt;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoleHelperService {

    private final RoleRepo roleRepo;
    private final AppMessageSource ms;
    private final RolePermissionRepo rolePermissionRepo;
    private final StaffActorService staffActorService;


    //#region Find Role in Scope
    public RoleEntity findByIdInScope(CurrentStaff actor, Long roleId) {
        return roleRepo.findByFacilityIdAndRoleId(actor.getFacilityId(), roleId).orElse(null);
    }

    public RoleEntity findInScopeByIdOrThrow(CurrentStaff actor, Long roleId) {
        RoleEntity roleEntity = findByIdInScope(actor, roleId);
        if (roleEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MRoleMgmt.role_not_found_title), ms.get(MRoleMgmt.role_not_found_details));
            throw HttpException.fromError(error);
        }
        return roleEntity;
    }

    public RoleEntity findActiveInScopeByIdOrThrow(CurrentStaff actor, Long roleId) {
        RoleEntity roleEntity = findInScopeByIdOrThrow(actor, roleId);
        if (!Boolean.TRUE.equals(roleEntity.getIsActive())) {
            HttpError error = HttpError.notFound(ms.get(MRoleMgmt.role_not_active_title), ms.get(MRoleMgmt.role_not_active_details));
            throw HttpException.fromError(error);
        }
        return roleEntity;
    }
    //#endregion


    //#region Build RoleDetails
    public RoleDetails buildRoleDetails(RoleEntity roleEntity) {
        if (roleEntity == null) {
            return null;
        }

        RoleDetails detail = new RoleDetails();
        detail.setRoleId(roleEntity.getRoleId());
        detail.setType(roleEntity.getType());
        detail.setIsDefault(roleEntity.getIsDefault());
        detail.setName(roleEntity.getName());
        detail.setDescription(roleEntity.getDescription());
        detail.setIsActive(roleEntity.getIsActive());
        detail.setInactivatedAt(roleEntity.getInactivatedAt());
        detail.setInactivatedReason(roleEntity.getInactivatedReason());

        // Find the Creator and Updater
        Map<Long, StaffActor> actorsMap = staffActorService.findAllByIds(
                Stream.of(roleEntity.getCreatedBy(), roleEntity.getUpdatedBy())
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet())
        );
        StaffActor creator = roleEntity.getCreatedBy() != null ? actorsMap.get(roleEntity.getCreatedBy()) : null;
        StaffActor updater = roleEntity.getUpdatedBy() != null ? actorsMap.get(roleEntity.getUpdatedBy()) : null;

        detail.setCreatedAt(roleEntity.getCreatedAt());
        detail.setCreator(creator);
        detail.setUpdatedAt(roleEntity.getUpdatedAt());
        detail.setUpdater(updater);

        // Set permissions
        List<RolePermissionEntity> perms = rolePermissionRepo.findByRoleId(roleEntity.getRoleId());
        Set<String> permIds = perms.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toSet());
        detail.setPermissions(permIds);

        return detail;
    }
    //#endregion


    //#region Find and Build RoleBase
    public RoleBase findRoleBaseById(Long id) {
        RoleEntity entity = roleRepo.findById(id).orElse(null);
        if (entity == null) {
            return null;
        }
        return buildRoleBase(entity);
    }

    public RoleBase requireRoleBaseById(Long roleId) {
        RoleBase roleBase = findRoleBaseById(roleId);
        if (roleBase == null) {
            throw new DataInConsistentException("Role ID not found: " + roleId);
        }
        return roleBase;
    }


    public RoleBase buildRoleBase(RoleEntity roleEntity) {
        RoleBase roleBase = new RoleBase();
        roleBase.setRoleId(roleEntity.getRoleId());
        roleBase.setType(roleEntity.getType());
        roleBase.setIsDefault(roleEntity.getIsDefault());
        roleBase.setName(roleEntity.getName());
        return roleBase;
    }
    //#endregion


}
