package sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.entity.MedHistEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmedicalhistory.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.RolePermissionEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetail;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedHistHelperService {

    private final StaffActorService staffActorService;

    public MedicalHistoryDetails buildMedHistDetail(MedHistEntity medHist) {
        if (medHist == null) {
            return null;
        }

        final Long createdId = medHist.getCreatedById();
        final Long updatedId = medHist.getUpdatedById();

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

        MedicalHistoryDetails detail = new MedicalHistoryDetails();
        detail.setAutoId(medHist.getId());
        detail.setFacilityId(medHist.getFacilityId());
        detail.setBranchId(medHist.getBranchId());
        detail.setMedWomanid(medHist.getMedWomanid());
        detail.setMedPasthistory(medHist.getMedPasthistory());
        detail.setMedPersonalhistory(medHist.getMedPersonalhistory());
        detail.setMedFamilyhistory(medHist.getMedFamilyhistory());
        detail.setMedPresentmedication(medHist.getMedPresentmedication());
        detail.setCreatedAt(medHist.getCreatedAt());
        detail.setCreator(creator);
        detail.setUpdatedAt(medHist.getUpdatedAt());
        detail.setUpdater(updater);

      /*  // Set permissions
        List<RolePermissionEntity> perms = rolePermissionRepo.findByRoleId(role.getId());
        Set<String> permIds = perms.stream().map(RolePermissionEntity::getPermissionId).collect(Collectors.toSet());
        detail.setPermissions(permIds);*/

        return detail;
    }

/*
    public List<MedicalHistoryDetails> buildRoleDetail(List<MedHistEntity> role) {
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

        MedicalHistoryDetails detail = new MedicalHistoryDetails();
        detail.setAutoId(role.getId());
        detail.setFacilityId(role.getFacilityId());
        detail.setBranchId(role.getBranchId());
        detail.setMedWomanid(role.getMedWomanid());
        detail.setMedPasthistory(role.getMedPasthistory());
        detail.setMedPersonalhistory(role.getMedPersonalhistory());
        detail.setMedFamilyhistory(role.getMedFamilyhistory());
        detail.setMedPresentmedication(role.getMedPresentmedication());
        detail.setCreatedAt(role.getCreatedAt());
        detail.setCreator(creator);
        detail.setUpdatedAt(role.getUpdatedAt());
        detail.setUpdater(updater);


        return detail;
    }
*/
}
