package sentia.aryamba.clinic_mgmt.modules.doctortimeslots.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto.DoctorAvailabilityDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TimeSlotDetailHelper {

    private final DoctorTimeslotRepository patientRepo;
    private final StaffActorService staffActorService;

    public DoctorTimeSlotDetails buildSlotDetailsFromId(Long patientId) {
        if (patientId == null) {
            return null;
        }
        Optional<DoctorTimeslot> patientOpt = patientRepo.findById(patientId);
        return buildPatientDetailsFromEntity(patientOpt.orElse(null));
    }

    public DoctorTimeSlotDetails buildPatientDetailsFromEntity(DoctorTimeslot entity) {
        if (entity == null) {
            return null;
        }
        DoctorTimeSlotDetails details = new DoctorTimeSlotDetails();

        // IDs
        details.setSlotId(entity.getSlotId());
        details.setSlotDate(entity.getSlotDate());
        details.setSlotStart(entity.getSlotStart());

        // Basic Info
        details.setSlotEnd(entity.getSlotEnd());
        details.setBookedBy(entity.getBookedBy());
        details.setBookingDate(entity.getBookingDate());
        details.setIsBooked(entity.getIsBooked());
        details.setDoctorId(entity.getDoctorId());

        // Contact Details
        details.setStatus(entity.getStatus());
        details.setFacilityId(entity.getFacilityId());
        details.setBranchId(entity.getBranchId());


        DoctorAvailabilityDTO dto = DoctorAvailabilityDTO.from(entity.getDoctorAvailability());

        details.setDoctorAvailability(dto);


        /*// Status
        details.setIsActive(entity.getIsActive());
        details.setInactivatedAt(entity.getInactivatedAt());
        details.setInactivatedReason(entity.getInactivatedReason());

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
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);*/

        return details;
    }
}
