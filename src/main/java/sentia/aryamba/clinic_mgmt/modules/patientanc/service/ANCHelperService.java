package sentia.aryamba.clinic_mgmt.modules.patientanc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientanc.entity.ANC;
import sentia.aryamba.clinic_mgmt.modules.patientanc.models.ANCDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetail;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ANCHelperService {

    private final StaffActorService staffActorService;


    public ANCDetails buildANCDetail(ANC role) {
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

        ANCDetails roleEntity = new ANCDetails();
        roleEntity.setId(role.getId());
        roleEntity.setAncWomanid(role.getAncWomanid());
        roleEntity.setAncDate(role.getAncDate());
        roleEntity.setAncType(role.getAncType());
        roleEntity.setAncSeenby(role.getAncSeenby());

        roleEntity.setAncWeight(role.getAncWeight());
        roleEntity.setAncBpsys(role.getAncBpsys());
        roleEntity.setAncBpdia(role.getAncBpdia());
        roleEntity.setAncPulse(role.getAncPulse());
        roleEntity.setAncGestdays(role.getAncGestdays());
        roleEntity.setAncGestweeks(role.getAncGestweeks());

        roleEntity.setAncSfh(role.getAncSfh());
        roleEntity.setAncPrescriptions(role.getAncPrescriptions());
        roleEntity.setAncPresentation(role.getAncPresentation());
        roleEntity.setAncFetalheart(role.getAncFetalheart());
        roleEntity.setAncComplaints(role.getAncComplaints());
        roleEntity.setAncRisks(role.getAncRisks());

        roleEntity.setAncPlanofmanagement(role.getAncPlanofmanagement());
        roleEntity.setAncDoctornotes(role.getAncDoctornotes());
        roleEntity.setAncTests(role.getAncTests());
        roleEntity.setAncScans(role.getAncScans());
        roleEntity.setAncNextvisitdate(role.getAncNextvisitdate());
        roleEntity.setAncAmounttocollect(role.getAncAmounttocollect());


        /*roleEntity.setCreated(role.getCreatedAt());
        roleEntity.setCreator(creator);
        roleEntity.setUpdatedAt(role.getUpdatedAt());
        roleEntity.setUpdater(updater);*/

        // Set permissions
       /* List<RolePermissionEntity> perms = rolePermissionRepo.findByRoleId(role.getId());
        Set<String> permIds = perms.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toSet());
        detail.setPermissions(permIds);*/

        return roleEntity;
    }
}
