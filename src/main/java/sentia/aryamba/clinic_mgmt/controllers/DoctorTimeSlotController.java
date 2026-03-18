package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotService;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotCancelResponse;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.services.DoctorTimeSlotUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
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

   /* @GetMapping("/confirmed-appointments")
    public ResponseEntity<List<ApptListItemProj>> getConfirmedAppointments(HttpServletRequest request,
            @RequestParam Long doctorId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {

        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<ApptListItem> appts =
                timeSlotService.getConfirmedAppointments(actor,doctorId, startTime, endTime);

        return ResponseEntity.ok(appts);
    }*/

}
