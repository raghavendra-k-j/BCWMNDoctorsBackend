package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObstetricHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ObstetricHistoryHelper {

    private final ObstetricHistoryRepo obstetricHistoryRepo;
    private final StaffActorService staffActorService;

    public ObstetricHistoryDetails buildObstetricHistoryFromId(String patientId, Integer pregnancyNo) {
        if (patientId == null) {
            return null;
        }
        Optional<ObstetricHistoryEntity> obsHistoryOpt = obstetricHistoryRepo.findByPatientIdAndPregnancyNo(patientId,pregnancyNo);
        return obsHistoryOpt.map(this::mapToObsHisDetails).orElse(null);
    }

     ObstetricHistoryDetails mapToObsHisDetails(ObstetricHistoryEntity req) {
        ObstetricHistoryDetails entity = new ObstetricHistoryDetails();

//        entity.setObstetricHistoryId(req.getObstetricHistoryId());
        entity.setBranchId(req.getBranchId());
        entity.setPatientId(req.getPatientId());
        entity.setPregnancyNo(req.getPregnancyNo());
        entity.setPregnancyYear(req.getPregnancyYear());
        entity.setPregnancyOutcome(req.getPregnancyOutcome());
        entity.setModeOfDelivery(req.getModeOfDelivery());
        entity.setGestationalAge(req.getGestationalAge());
        entity.setBabyGender(req.getBabyGender());
        entity.setBabyWeight(req.getBabyWeight());
        entity.setRisks(req.getRisks());
        entity.setRemarks(req.getRemarks());
        entity.setConceptionMode(req.getConceptionMode());
        entity.setFetusCount(req.getFetusCount());
        entity.setFetusDetails(req.getFetusDetails());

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


    public List<ObstetricHistoryDetails> buildScopedObstetricHistoryList(Long branchId, String patientId) {
        if ( branchId == null || patientId == null) {
            return null;
        }
        List<ObstetricHistoryEntity> obsHistList =
                obstetricHistoryRepo.findByBranchIdAndPatientId( branchId, patientId);

        if (obsHistList.isEmpty()) {
            return null;
        }

        return obsHistList.stream()
                .map(this::mapToObsHisDetails)
                .collect(Collectors.toList());
    }

    public List<ObstetricHistoryDetails> buildScopedObstetricHistoryList(String patientId) {
        if (patientId == null) {
            return null;
        }
        List<ObstetricHistoryEntity> obsHistList =
                obstetricHistoryRepo.findByPatientId(patientId);

        if (obsHistList.isEmpty()) {
            return null;
        }

        return obsHistList.stream()
                .map(this::mapToObsHisDetails)
                .collect(Collectors.toList());
    }

    public ObstetricHistoryDetails buildObstetricHistory(ObstetricHistoryEntity obstetricHistoryEntity) {
        if (obstetricHistoryEntity == null) {
            return null;
        }

        final Long createdId = obstetricHistoryEntity.getCreatedBy();
        final Long updatedId = obstetricHistoryEntity.getUpdatedBy();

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

        ObstetricHistoryDetails detail = new ObstetricHistoryDetails();
        detail.setPatientId(obstetricHistoryEntity.getPatientId());

        detail.setBranchId(obstetricHistoryEntity.getBranchId());
        detail.setPregnancyNo(obstetricHistoryEntity.getPregnancyNo());
        detail.setPregnancyOutcome(obstetricHistoryEntity.getPregnancyOutcome());
        detail.setPregnancyYear(obstetricHistoryEntity.getPregnancyYear());
        detail.setGestationalAge(obstetricHistoryEntity.getGestationalAge());
        detail.setBabyGender(obstetricHistoryEntity.getBabyGender());
        detail.setBabyWeight(obstetricHistoryEntity.getBabyWeight());
        detail.setRisks(obstetricHistoryEntity.getRisks());
        detail.setRemarks(obstetricHistoryEntity.getRemarks());
        detail.setBabyWeight(obstetricHistoryEntity.getBabyWeight());
        detail.setConceptionMode(obstetricHistoryEntity.getConceptionMode());
        detail.setFetusCount(obstetricHistoryEntity.getFetusCount());
        detail.setFetusDetails(obstetricHistoryEntity.getFetusDetails());


        /*patient.setCreatedBy(dto.getCreated_by());
        patient.setCreatedAt(dto.getCreated_at());
        patient.setUpdatedBy(dto.getUpdated_by());
        patient.setUpdatedAt(dto.getUpdated_at());*/


        return detail;
    }
}
