package sentia.aryamba.clinic_mgmt.modules.doctor_availability.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.CreateTimeSlotReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.CreateTimeSlotService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/doctor-timeslots")
@RequiredArgsConstructor
@Tag(name = "Doctor Timeslots", description = "Operations for managing doctor time slots")
public class DoctorTimeslotController {

    private final CreateTimeSlotService createTimeSlotService;
    private final CurrentActorService currentActorService;
    private final DoctorTimeslotRepository doctorTimeslotRepository;
    private final TimeSlotGenerationService timeSlotGenerationService;


    @PostMapping
    @Operation(summary = "Create a new time slot for a doctor")
    public ResponseEntity<Long> createTimeSlot(
            HttpServletRequest request,
            @RequestBody CreateTimeSlotReq req
    ) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        Long slotId = createTimeSlotService.createTimeSlot(actor, req);
        return ResponseEntity.ok(slotId);
    }

    @GetMapping("/{doctorId}")
    @Operation(summary = "List all raw timeslots for a specific doctor")
    public ResponseEntity<List<DoctorTimeslot>> listTimeslots(@PathVariable("doctorId") Long doctorId) {
        List<DoctorTimeslot> timeslots = doctorTimeslotRepository.findByDoctorId(doctorId);
        return ResponseEntity.ok(timeslots);
    }

    @Scheduled(cron = "0 0 2 1 */3 ?") // Every 3 months, 2 AM
    public void generateSlotsForNextQuarter() {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(3);
//        timeSlotGenerationService.generateDoctorTimeslotsAsync(savedEntity,actor);

    }
}
