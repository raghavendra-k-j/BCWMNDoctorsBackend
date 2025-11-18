package sentia.aryamba.clinic_mgmt.modules.patientmgmt.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObsSummaryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.ObstetricSummaryRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ObstetricHistoryHelper {

    private final ObstetricSummaryRepo patientMedicalHistoryRepo;
    private final StaffActorService staffActorService;

    public ObstetricSummaryDetails buildObstetricSummaryFromId(Long patientId) {
        if (patientId == null) {
            return null;
        }
        Optional<ObsSummaryEntity> patientOpt = patientMedicalHistoryRepo.findByPatientId(patientId);
        return patientOpt.map(this::mapToPatientDetails).orElse(null);
    }

    private ObstetricSummaryDetails mapToPatientDetails(ObsSummaryEntity req) {
        ObstetricSummaryDetails entity = new ObstetricSummaryDetails();

//        entity.setPatientId(req.getPatientId());
        entity.setBranachId(req.getBranchId());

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
