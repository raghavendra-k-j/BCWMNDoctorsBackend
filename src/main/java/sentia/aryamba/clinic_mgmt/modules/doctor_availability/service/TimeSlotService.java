package sentia.aryamba.clinic_mgmt.modules.doctor_availability.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorAvailabilityRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.repo.QueryBookedApptListRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final DoctorTimeslotRepository doctorTimeslotRepository;
    private final ApptRepo apptRepo;
    private final StaffAccessService staffAccessService;
    QueryBookedApptListRepo bookedQueryApptRepo;
    private final DoctorAvailabilityRepository doctorAvailabilityRepository;


    public boolean areSlotsBooked(CurrentActor actor,Long doctorId, LocalDateTime start, LocalDateTime end) {

        checkPermissions(actor);
        String[] status = new String[]{"Booked","On Hold"};

        return doctorTimeslotRepository
                .existsByDoctorIdAndStatusInAndIsActiveTrueAndSlotStartBetweenAndSlotStartGreaterThanEqual(
                        doctorId,status,
                        start,
                        end, LocalDateTime.now());
    }

    public boolean checkByFaclityAreSlotsBooked(CurrentActor actor, Long facilityId, LocalDateTime start, LocalDateTime end)
    {
        checkPermissions(actor);
        String[] status = new String[]{"Booked","On Hold"};

        return doctorTimeslotRepository.existsByFacilityIdAndStatusInAndIsActiveTrueAndSlotStartBetween(facilityId,status,start, end);

    }

    private void checkPermissions(CurrentActor actor) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.DOCTOR_UNAVAILABILITY_EDIT);
        }
    }

    public boolean hasImpactOnBookedSlots(
            CurrentActor actor,
            Long doctorId,
            LocalDate newStartDate,
            LocalDate newEndDate,
            LocalTime newStartTime,
            LocalTime newEndTime,
            Integer newSlotDuration, Integer oldSlotDuration, List<BreakSlotDTO> newBreakSlots, Long availabilityId
            ) {
        checkPermissions(actor);

        String[] status = {"Booked", "On Hold"};

        // 1. Fetch all booked slots in OLD availability range
        List<DoctorTimeslot> bookedSlots =
                doctorTimeslotRepository.findByDoctorIdAndDoctorAvailability_AvailabilityIdAndStatusInAndIsActiveTrue(
                        doctorId,availabilityId,status
                );


        if (bookedSlots.isEmpty()) {
            return false; // no impact
        }

        for(DoctorTimeslot doctorTimeslot : bookedSlots)
        {
            LocalDateTime slotStart = doctorTimeslot.getSlotStart();

            // ❌ Rule 1: Slot falls outside new date range
            if (slotStart.isBefore(newStartDate.atTime(newStartTime)) || slotStart.isAfter(newEndDate.atTime(newEndTime))) {
                return true;
            }

            // ❌ Rule 2: Slot time outside new time window
            LocalTime time = slotStart.toLocalTime();
            if (time.isBefore(newStartTime) || time.plusMinutes(newSlotDuration).isAfter(newEndTime)) {
                return true;
            }

            // ❌ Rule 3: Slot duration mismatch
            if (!oldSlotDuration.equals(newSlotDuration)) {
                return true;
            }

            if (isBreakSlotImpactingBookings(bookedSlots, newBreakSlots)) {
                return true; // IMPACT EXISTS
            }
        }

        return false; // safe to modify
    }

    private boolean isBreakSlotImpactingBookings(
            List<DoctorTimeslot> bookedSlots,
            List<BreakSlotDTO> newBreakSlots) {

        if (newBreakSlots == null || newBreakSlots.isEmpty()) {
            return false;
        }

        for (DoctorTimeslot slot : bookedSlots) {

            LocalTime slotStart = slot.getSlotStart().toLocalTime();
            LocalTime slotEnd = slot.getSlotEnd().toLocalTime();

            for (BreakSlotDTO breakSlot : newBreakSlots) {

//                LocalTime breakStart = breakSlot.getStart());
//                LocalTime breakEnd = parseTime(breakSlot.getEnd());

                // ❌ overlap condition
                boolean isOverlap = !(slotEnd.isBefore(breakSlot.getStart()) || slotStart.isAfter(breakSlot.getEnd()));

                if (isOverlap) {
                    return true;
                }
            }
        }

        return false;
    }
}
