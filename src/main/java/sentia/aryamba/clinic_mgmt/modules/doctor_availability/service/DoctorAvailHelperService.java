package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorAvailHelperService {


    private final StaffAccessService staffAccessService;
    private final DoctorAvailabilityRepository currentPregnancyRepo;
    private final AppMessageSource ms;
    private final StaffActorService staffActorService;

    public List<DoctorAvailabilityDetails> buildScopedPregnancyDetails(Long patientId) {
        if (  patientId == null) {
            return null;
        }
        List<DoctorAvailability> currentPregOpt =
                currentPregnancyRepo.findByDoctorId(patientId);
        return currentPregOpt.stream()
                .map(this::mapToPregDetails)
                .collect(Collectors.toList());

    }

    private DoctorAvailabilityDetails mapToPregDetails(DoctorAvailability req) {
        DoctorAvailabilityDetails entity = new DoctorAvailabilityDetails();

        entity.setDoctorId(req.getDoctorId());
        entity.setBranchId(req.getBranchId());
        entity.setFacilityId(req.getFacilityId());
        entity.setId(req.getAvailabilityId());
        entity.setConsultationType(req.getConsultationType());
        entity.setDayOfWeek(req.getDayOfWeek());
        entity.setStartTime(req.getStartTime());
        entity.setEndTime(req.getEndTime());
        entity.setSlotDuration(req.getSlotDuration());

        entity.setBreakSlots(req.getBreakSlots());
        entity.setBufferTime(req.getBufferTime());
        entity.setEffectiveFrom(req.getEffectiveFrom());
        entity.setEffectiveTo(req.getEffectiveTo());
        entity.setIsRecurring(req.getIsRecurring());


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
}
