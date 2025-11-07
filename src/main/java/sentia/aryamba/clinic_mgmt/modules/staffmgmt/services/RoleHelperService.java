package sentia.aryamba.clinic_mgmt.modules.staffmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RoleEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleBase;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetail;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RoleRepo;

import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.RolePermissionRepo;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleHelperService {

    private final RoleRepo roleRepo;
    private final StaffActorService staffActorService;
    private final RolePermissionRepo rolePermissionRepo;

    public RoleBase requireRoleById(Long id) {
        RoleEntity entity = roleRepo.findById(id).orElse(null);
        if (entity == null) {
            throw new IllegalArgumentException("Role not found with id: " + id);
        }
        return buildRoleBase(entity);
    }

    public RoleBase findRoleById(Long id) {
        RoleEntity entity = roleRepo.findById(id).orElse(null);
        if (entity == null) {
            return null;
        }
        return buildRoleBase(entity);
    }


    public RoleBase buildRoleBase(RoleEntity entity) {
        RoleBase roleBase = new RoleBase();
        roleBase.setId(entity.getId());
        roleBase.setType(entity.getType());
        roleBase.setIsDefault(entity.getIsDefault());
        roleBase.setName(entity.getName());
        return roleBase;
    }

    @SuppressWarnings("ExtractMethodRecommender")
    public RoleDetail buildRoleDetail(RoleEntity role) {
        if (role == null) {
            return null;
        }

        final Long createdId = role.getCreatedById();
        final Long updatedId = role.getUpdatedById();

        // Collect unique, non-null actor IDs
        Set<Long> actorIds = new HashSet<>(2);
        if (createdId != null) actorIds.add(createdId);
        if (updatedId != null) actorIds.add(updatedId);

        // Fetch actors only if needed
        Map<Long, StaffActor> actorsMap = actorIds.isEmpty()
                ? Collections.emptyMap()
                : staffActorService.findAllByIds(actorIds);

        // Resolve creator/updater with null guards; reuse lookup if IDs are equal
        StaffActor creator = (createdId != null) ? actorsMap.get(createdId) : null;
        StaffActor updater = (updatedId != null)
                ? (Objects.equals(updatedId, createdId) ? creator : actorsMap.get(updatedId))
                : null;

        RoleDetail detail = new RoleDetail();
        detail.setId(role.getId());
        detail.setType(role.getType());
        detail.setIsDefault(role.getIsDefault());
        detail.setName(role.getName());
        detail.setDescription(role.getDescription());
        detail.setIsActive(role.getIsActive());
        detail.setActivatedAt(role.getActivatedAt());
        detail.setInactivatedAt(role.getInactivatedAt());
        detail.setInactivatedReason(role.getInactivatedReason());
        detail.setCreatedAt(role.getCreatedAt());
        detail.setCreator(creator);
        detail.setUpdatedAt(role.getUpdatedAt());
        detail.setUpdater(updater);

        // Set permissions
        List<RolePermissionEntity> perms = rolePermissionRepo.findByRoleId(role.getId());
        Set<String> permIds = perms.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toSet());
        detail.setPermissions(permIds);

        return detail;
    }

}
