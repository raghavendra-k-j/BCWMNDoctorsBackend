package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.AvailabilityImpactRequest;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.BreakSlotDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotService;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotCancelResponse;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.services.DoctorTimeSlotUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/doctor/timeslots")
@RequiredArgsConstructor
public class DoctorTimeSlotController {

    private final CurrentActorService currentActorService;
    private final TimeSlotGenerationService timeSlotGenerationService;
    private final DoctorTimeSlotUpsertService dotorTimeSlotUpsertService;
    private final TimeSlotService timeSlotService;


    // Update an existing role
    @PostMapping("/{slotId}/cancelappointment")
    public ResponseEntity<List<DoctorTimeSlotCancelResponse>> update(HttpServletRequest request, @PathVariable("slotId") List<Long> slotId) {
        CurrentStaff staff = currentActorService.requireFromRequest(request);
        List<DoctorTimeSlotCancelResponse> res = dotorTimeSlotUpsertService.cancelAppointments(staff,slotId);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/is-slots-booked")
    public ResponseEntity<Boolean> checkBookedSlots(HttpServletRequest request,
            @RequestParam Long doctorId,
            @RequestParam LocalDateTime startDateTime,
            @RequestParam LocalDateTime endDateTime) {

        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        boolean booked = timeSlotService.areSlotsBooked(actor,doctorId, startDateTime, endDateTime);
        return ResponseEntity.ok(booked);
    }

    @GetMapping("/is-slots-booked-for-facility")
    public ResponseEntity<Boolean> checkBookedSlotsForFacility(HttpServletRequest request,
                                                    @RequestParam Long facilityId,
                                                    @RequestParam LocalDateTime startDateTime,
                                                    @RequestParam LocalDateTime endDateTime) {

        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        boolean booked = timeSlotService.checkByFaclityAreSlotsBooked(actor,facilityId, startDateTime, endDateTime);
        return ResponseEntity.ok(booked);
    }

    @PostMapping("/check-availability-impact")
    public ResponseEntity<Boolean> checkAvailabilityImpact(
            HttpServletRequest request,
            @RequestBody AvailabilityImpactRequest requestDto
            ) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);

        boolean hasImpact = timeSlotService.hasImpactOnBookedSlots(
                actor,
               requestDto);

        return ResponseEntity.ok(hasImpact);
    }

    @PostMapping("/check-availability-impact-on-facilityunavailability")
    public ResponseEntity<Boolean> checkAvailabilityImpactOnFacilityUnAvailability(
            HttpServletRequest request,
            @RequestParam Long facilityId,
            @RequestBody AvailabilityImpactRequest requestDto) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);

        boolean hasImpact = timeSlotService.hasImpactOnBookedSlotsForFacilityUnavalability(
                actor,facilityId,
                requestDto);

        return ResponseEntity.ok(hasImpact);
    }

}
