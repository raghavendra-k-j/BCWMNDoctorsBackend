package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotService;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotCancelResponse;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.services.DoctorTimeSlotUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.time.LocalDateTime;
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
    public ResponseEntity<Boolean> checkBookedSlots(
            @RequestParam Long doctorId,
            @RequestParam LocalDateTime startDateTime,
            @RequestParam LocalDateTime endDateTime) {

        boolean booked = timeSlotService.areSlotsBooked(doctorId, startDateTime, endDateTime);

        return ResponseEntity.ok(booked);
    }
}
