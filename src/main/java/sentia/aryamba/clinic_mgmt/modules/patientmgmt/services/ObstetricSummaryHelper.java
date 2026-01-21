package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObsSummaryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricSummaryRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ObstetricSummaryHelper {

    private final ObstetricSummaryRepo obstetricSummaryRepo;
    private final StaffActorService staffActorService;

    public ObstetricSummaryDetails buildObstetricSummaryFromId(String patientId) {
        if (patientId == null) {
            return null;
        }
        Optional<ObsSummaryEntity> patientOpt = obstetricSummaryRepo.findByPatientId(patientId);
        return patientOpt.map(this::mapToObsSummaryDetails).orElse(null);
    }

    private ObstetricSummaryDetails mapToObsSummaryDetails(ObsSummaryEntity req) {
        ObstetricSummaryDetails entity = new ObstetricSummaryDetails();

//        entity.setPatientId(req.getPatientId());
        entity.setBranchId(req.getBranchId());

        /*entity.setBranchId(actor.getBranchId());
        entity.setCre(actor.getId());
        entity.setUpdatedBy(actor.getId());*/

        entity.setPatientId(req.getPatientId());
        entity.setGravida(req.getGravida());
        entity.setPara(req.getPara());
        entity.setTotalAbortions(req.getTotalAbortions());
        entity.setTotalTermBirths(req.getTotalTermBirths());
        entity.setTotalLivingChildren(req.getTotalLivingChildren());
        entity.setTotalMiscarriages(req.getTotalMiscarriages());
        entity.setTotalPretermBirths(req.getTotalPretermBirths());
        entity.setEctopic(req.getEctopic());

        entity.setCreatedAt(req.getCreatedAt());
        entity.setUpdatedAt(req.getUpdatedAt());

        Long createdById = req.getCreatedBy();
        Long updatedById = req.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

        Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

        entity.setCreator(createdById != null ? actors.get(createdById) : null);
        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null);
        return entity;
    }

    public ObstetricSummaryDetails buildScopedObsSummaryDetails(String patientId) {
        if ( patientId == null) {
            return null;
        }
        Optional<ObsSummaryEntity> obsSummaryOpt =
                obstetricSummaryRepo.findByPatientId(  patientId);
        return obsSummaryOpt.map(this::mapToObsSummaryDetails).orElse(null);
    }

    public ObstetricSummaryDetails buildObstetricSummary(ObsSummaryEntity obsSummaryEntity) {
        if (obsSummaryEntity == null) {
            return null;
        }

        /*final Long createdId = obsSummaryEntity.getCreatedBy();
        final Long updatedId = obsSummaryEntity.getUpdatedBy();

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
                : null;*/



        ObstetricSummaryDetails detail = new ObstetricSummaryDetails();
        detail.setPatientId(obsSummaryEntity.getPatientId());

        detail.setObsSummaryId(obsSummaryEntity.getObsSummaryId());
//        detail.setFacilityId(updatedPatient.getFacilityId());
        detail.setBranchId(obsSummaryEntity.getBranchId());
//        detail.setUserId(patient.getUserId());
        detail.setGravida(obsSummaryEntity.getGravida());
        detail.setPara(obsSummaryEntity.getPara());
        detail.setTotalLivingChildren(obsSummaryEntity.getTotalLivingChildren());

        detail.setTotalAbortions(obsSummaryEntity.getTotalAbortions());
        detail.setTotalMiscarriages(obsSummaryEntity.getTotalMiscarriages());
        detail.setTotalTermBirths(obsSummaryEntity.getTotalTermBirths());
        detail.setTotalPretermBirths(obsSummaryEntity.getTotalPretermBirths());
        detail.setEctopic(obsSummaryEntity.getEctopic());


        detail.setCreatedAt(obsSummaryEntity.getCreatedAt());
        detail.setUpdatedAt(obsSummaryEntity.getUpdatedAt());

        Long createdById = obsSummaryEntity.getCreatedBy();
        Long updatedById = obsSummaryEntity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

        Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

        detail.setCreator(createdById != null ? actors.get(createdById) : null);
        detail.setUpdater(updatedById != null ? actors.get(updatedById) : null);


        /*patient.setCreatedBy(dto.getCreated_by());
        patient.setCreatedAt(dto.getCreated_at());
        patient.setUpdatedBy(dto.getUpdated_by());
        patient.setUpdatedAt(dto.getUpdated_at());*/


        return detail;
    }


}
