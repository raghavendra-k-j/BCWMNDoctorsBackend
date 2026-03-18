package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorAvailability;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorNonWorkingDay;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DocAvailDetailHelper {

    private final DoctorAvailabilityRepository patientRepo;
    private final StaffActorService staffActorService;

    public DoctorAvailabilityDetails buildPatientDetailsFromEntity(DoctorAvailability entity) {
        if (entity == null) {
            return null;
        }
        DoctorAvailabilityDetails details = new DoctorAvailabilityDetails();

        // IDs
        details.setId(entity.getAvailabilityId());
        details.setFacilityId(entity.getFacilityId());
        details.setBranchId(entity.getBranchId());

        // Basic Info
        details.setDoctorId(entity.getDoctorId());
        details.setDayOfWeek(entity.getDayOfWeek());
        details.setStartTime(entity.getStartTime());
        details.setEndTime(entity.getEndTime());
        details.setConsultationType(entity.getConsultationType());
        details.setEffectiveFrom(entity.getEffectiveFrom());

        // Contact Details
        details.setEffectiveTo(entity.getEffectiveTo());
        details.setIncludeFacilityHoliday(entity.getIncludeFacilityHoliday());
        details.setBufferTime(entity.getBufferTime());
        details.setSlotDuration(entity.getSlotDuration());
        details.setBreakSlots(entity.getBreakSlots());

        // Status
      /*  details.setIsActive(entity.getIsActive());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());*/

        // Audit Info
        details.setCreatedAt(entity.getCreatedAt());
        details.setUpdatedAt(entity.getUpdatedAt());

        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);

        return details;
    }

    public DoctorAvailabilityDetails buildDoctorNonWorkingDaysFromId(Long doctorId, Long batchId) {
        if (doctorId  == null || batchId == null) {
            return null;
        }
        DoctorAvailability doctorNonWorkingDaysOpt = patientRepo.findByDoctorIdAndAvailabilityIdAndIsActiveTrue(doctorId,batchId);
        return buildPatientDetailsFromEntity(doctorNonWorkingDaysOpt);
    }
}
