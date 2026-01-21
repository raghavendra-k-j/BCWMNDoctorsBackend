package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.MedicalHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.*;

@Service
@RequiredArgsConstructor
public class MedicalHistoryHelper {

    private final MedicalHistoryRepo patientMedicalHistoryRepo;
    private final StaffActorService staffActorService;


    public MedicalHistoryDetails buildMedicalHistoryFromId(String patientId) {
        if (patientId == null) {
            return null;
        }
        Optional<MedicalHistoryEntity> medHistoryOpt = patientMedicalHistoryRepo.findByPatientId(patientId);
        return medHistoryOpt.map(this::mapToMedHisDetails).orElse(null);
    }

    private MedicalHistoryDetails mapToMedHisDetails(MedicalHistoryEntity req) {
        MedicalHistoryDetails entity = new MedicalHistoryDetails();

        entity.setMedHistoryId(req.getMedHistoryId());
        entity.setBranchId(req.getBranchId());
        entity.setPatientId(req.getPatientId());
        entity.setPastHistory(req.getPastHistory());
        entity.setPastHistoryHasRisk(req.getPastHistoryHasRisk());
        entity.setPersonalHistory(req.getPersonalHistory());
        entity.setPersonalHistoryHasRisk(req.getPersonalHistoryHasRisk());
        entity.setFamilyHistory(req.getFamilyHistory());
        entity.setFamilyHistoryHasRisk(req.getFamilyHistoryHasRisk());
        entity.setPresentMedication(req.getPresentMedication());
        entity.setAllergies(req.getAllergies());
        entity.setSurgicalHistory(req.getSurgicalHistory());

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

    public MedicalHistoryDetails buildScopedMedicalHistoryDetails( Long branchId, String patientId) {
        if ( branchId == null || patientId == null) {
            return null;
        }
        Optional<MedicalHistoryEntity> medicalHistOpt =
                patientMedicalHistoryRepo.findByBranchIdAndPatientId( branchId, patientId);
        return medicalHistOpt.map(this::mapToMedHisDetails).orElse(null);
    }

    public MedicalHistoryDetails buildMedicalHistoryDetail(MedicalHistoryEntity updatedPatient) {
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

        MedicalHistoryDetails detail = new MedicalHistoryDetails();
        detail.setPatientId(updatedPatient.getPatientId());

//        detail.setWomanId(patient.getPatientId());
//        detail.setFacilityId(updatedPatient.getFacilityId());
        detail.setBranchId(updatedPatient.getBranchId());
//        detail.setUserId(patient.getUserId());
        detail.setMedHistoryId(updatedPatient.getMedHistoryId());
        detail.setPastHistory(updatedPatient.getPastHistory());
        detail.setPastHistoryHasRisk(updatedPatient.getPastHistoryHasRisk());

        detail.setPersonalHistory(updatedPatient.getPersonalHistory());
        detail.setPersonalHistoryHasRisk(updatedPatient.getPersonalHistoryHasRisk());
        detail.setFamilyHistoryHasRisk(updatedPatient.getFamilyHistoryHasRisk());
        detail.setFamilyHistory(updatedPatient.getFamilyHistory());
        detail.setAllergies(updatedPatient.getAllergies());
        detail.setSurgicalHistory(updatedPatient.getSurgicalHistory());
        detail.setPresentMedication(updatedPatient.getPresentMedication());



        /*patient.setCreatedBy(dto.getCreated_by());
        patient.setCreatedAt(dto.getCreated_at());
        patient.setUpdatedBy(dto.getUpdated_by());
        patient.setUpdatedAt(dto.getUpdated_at());*/


        return detail;
    }

    /*public MedicalHistoryDetails buildScopedMedicalHistoryDetailsAllergies(String allergies) {

        Optional<MedicalHistoryEntity> medicalHistOpt =
                patientMedicalHistoryRepo.findByAllergies(allergies);
        return medicalHistOpt.map(this::mapToMedHisDetails).orElse(null);
    }*/
}


