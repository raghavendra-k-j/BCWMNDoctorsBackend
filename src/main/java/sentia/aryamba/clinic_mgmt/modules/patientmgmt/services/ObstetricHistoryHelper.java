package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObstetricHistoryEntity;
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

    public ObstetricHistoryDetails buildObstetricHistoryFromId(Long patientId, Integer pregnancyNo) {
        if (patientId == null) {
            return null;
        }
        Optional<ObstetricHistoryEntity> obsHistoryOpt = obstetricHistoryRepo.findByPatientIdAndPregnancyNo(patientId,pregnancyNo);
        return obsHistoryOpt.map(this::mapToObsHisDetails).orElse(null);
    }

    private ObstetricHistoryDetails mapToObsHisDetails(ObstetricHistoryEntity req) {
        ObstetricHistoryDetails entity = new ObstetricHistoryDetails();

        entity.setObstetricHistoryId(req.getObstetricHistoryId());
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


    public List<ObstetricHistoryDetails> buildScopedObstetricHistoryList(Long branchId, Long patientId) {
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
}
