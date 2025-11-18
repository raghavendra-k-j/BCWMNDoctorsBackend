package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientMedicalHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MedicalHistoryHelper {

    private final PatientMedicalHistoryRepo patientMedicalHistoryRepo;
    private final StaffActorService staffActorService;


    public MedicalHistoryDetails buildPatientDetailsFromId(Long patientId) {
        if (patientId == null) {
            return null;
        }
        Optional<MedicalHistoryEntity> patientOpt = patientMedicalHistoryRepo.findByPatientId(patientId);
        return patientOpt.map(this::mapToPatientDetails).orElse(null);
    }

    private MedicalHistoryDetails mapToPatientDetails(MedicalHistoryEntity req) {
        MedicalHistoryDetails entity = new MedicalHistoryDetails();

//        entity.setPatientId(req.getPatientId());
        entity.setBranchId(req.getBranchId());

        /*entity.setBranchId(actor.getBranchId());
        entity.setCre(actor.getId());
        entity.setUpdatedBy(actor.getId());*/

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


        Long createdById = req.getCreatedBy();
        Long updatedById = req.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);

       /* Map<Long, StaffActor> actors = actorIds.isEmpty()
                ? Map.of()
                : staffActorService.findAllByIds(actorIds);

        entity.setCreator(createdById != null ? actors.get(createdById) : null);
        entity.setUpdater(updatedById != null ? actors.get(updatedById) : null);
*/
        return entity;
    }
}


