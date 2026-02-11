package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.CurrentPregnancyEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CurrentPregnancyHelper {


    private final StaffAccessService staffAccessService;
    private final CurrentPregnancyRepo currentPregnancyRepo;
    private final AppMessageSource ms;
    private final StaffActorService staffActorService;


    public CurrentPregnancyDetails buildPregnancyFromId(String patientId, Integer patientPregId) {
        if (patientId == null) {
            return null;
        }
        Optional<CurrentPregnancyEntity> pregnacyOpt = currentPregnancyRepo.findByPatientIdAndPatientPregId(patientId,patientPregId);
        return pregnacyOpt.map(this::mapToPregDetails).orElse(null);
    }

    private CurrentPregnancyDetails mapToPregDetails(CurrentPregnancyEntity req) {
        CurrentPregnancyDetails entity = new CurrentPregnancyDetails();

        entity.setCurPregId(req.getCurPregId());
        entity.setBranchId(req.getBranchId());
        entity.setPatientId(req.getPatientId());
        entity.setPatientPregId(req.getPatientPregId());
        entity.setLmpDate(req.getLmpDate());
        entity.setEddDate(req.getEddDate());
        entity.setScanEDD(req.getScanEDD());
        entity.setGestationAge(req.getGetstaionAge());
        entity.setEndDate(req.getEndDate());
        entity.setOutCome(req.getOutCome());
        entity.setConceptionMode(req.getConceptionMode());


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

    public CurrentPregnancyDetails buildScopedCurrentPregnancyDetails(  String patientId, Integer patientPregId) {
        Optional<CurrentPregnancyEntity> currentPregOpt = null;

        if ( patientPregId == null || patientId == null) {
            return null;
        }
        if(patientPregId == 0)
            currentPregOpt = currentPregnancyRepo.findTopByPatientIdOrderByPatientPregIdDesc(patientId);
        else
       currentPregOpt =
                currentPregnancyRepo.findByPatientIdAndPatientPregId(  patientId,patientPregId);
        return currentPregOpt.map(this::mapToPregDetails).orElse(null);
    }

    public List<CurrentPregnancyDetails> buildScopedPregnancyDetails(  String patientId) {
        if (  patientId == null) {
            return null;
        }
        List<CurrentPregnancyEntity> currentPregOpt =
                currentPregnancyRepo.findByPatientId(patientId);
        return currentPregOpt.stream()
                .map(this::mapToPregDetails)
                .collect(Collectors.toList());

    }

    public CurrentPregnancyDetails buildCurrentPreg(CurrentPregnancyEntity updatedPatient) {
        if (updatedPatient == null) {
            return null;
        }

        final Long createdId = updatedPatient.getCreatedBy();
        final Long updatedId = updatedPatient.getUpdatedBy();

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

        CurrentPregnancyDetails detail = new CurrentPregnancyDetails();
        detail.setPatientId(updatedPatient.getPatientId());

//        detail.setWomanId(patient.getPatientId());
//        detail.setFacilityId(updatedPatient.getFacilityId());
        detail.setBranchId(updatedPatient.getBranchId());
//        detail.setUserId(patient.getUserId());
        detail.setCurPregId(updatedPatient.getCurPregId());
        detail.setPatientPregId(updatedPatient.getPatientPregId());
        detail.setLmpDate(updatedPatient.getLmpDate());
        detail.setEddDate(updatedPatient.getEddDate());

        detail.setScanEDD(updatedPatient.getScanEDD());
        detail.setGestationAge(updatedPatient.getGetstaionAge());
        detail.setEndDate(updatedPatient.getEndDate());
        detail.setOutCome(updatedPatient.getOutCome());
        detail.setConceptionMode(updatedPatient.getConceptionMode());



        /*patient.setCreatedBy(dto.getCreated_by());
        patient.setCreatedAt(dto.getCreated_at());
        patient.setUpdatedBy(dto.getUpdated_by());
        patient.setUpdatedAt(dto.getUpdated_at());*/


        return detail;
    }
}
