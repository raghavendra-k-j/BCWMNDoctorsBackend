package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.CreateTimeSlotReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class CreateTimeSlotService {

    private final DoctorTimeslotRepository doctorTimeslotRepository;
    private final DoctorRepo doctorRepo;
    private final StaffAccessService staffAccessService;

    @Transactional
    public Long createTimeSlot(CurrentStaff actor, CreateTimeSlotReq req) {
        // Permission check
        staffAccessService.ensureAuthorized(actor);

        // Validate request
        if (req.getDoctorId() == null) {
            throw HttpException.badRequest("Doctor ID is required");
        }
        if (req.getStartsAt() == null) {
            throw HttpException.badRequest("Start time is required");
        }
        if (req.getEndsAt() == null) {
            throw HttpException.badRequest("End time is required");
        }
        if (!req.getEndsAt().isAfter(req.getStartsAt())) {
            throw HttpException.badRequest("End time must be after start time");
        }

        // Verify doctor exists
        doctorRepo.findByStaffId(req.getDoctorId())
                .orElseThrow(() -> HttpException.notFound("Doctor not found with ID: " + req.getDoctorId()));

        // Extract the date from startsAt
        LocalDate slotDate = req.getStartsAt().toLocalDate();

        // Build entity
        DoctorTimeslot timeslot = DoctorTimeslot.builder()
                .facilityId(actor.getFacilityId())
                .branchId(actor.getBranchId())
                .doctorId(req.getDoctorId())
                .slotDate(slotDate)
                .slotStart(req.getStartsAt())
                .slotEnd(req.getEndsAt())
                .isBooked(false)
                .status(SlotStatus.AVAILABLE.getLabel())
                .createdBy(actor.getId())
                .updatedBy(actor.getId())
                .build();

        // Save the timeslot
        DoctorTimeslot saved = doctorTimeslotRepository.save(timeslot);

        // Return just the ID
        return saved.getSlotId();
    }
}
