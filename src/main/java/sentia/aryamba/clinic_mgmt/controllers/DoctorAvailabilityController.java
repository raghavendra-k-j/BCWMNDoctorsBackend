package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.DoctorAvailabilityUpsertService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.AvailabilityService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/doctor/availability")
@RequiredArgsConstructor
public class DoctorAvailabilityController {

    private final CurrentActorService currentActorService;
    private final AvailabilityService doctorAvailService;
    private final DoctorAvailabilityUpsertService doctorAvailabilityUpsertService;

    @PostMapping
    @Operation(summary = "Create Doctor Availability", description = "Create a new Doctor Availability")
    public ResponseEntity<DoctorAvailabilityDetails> createDoctorAvailability(HttpServletRequest request, @Valid @RequestBody DoctorAvailabilityUpsertReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        DoctorAvailabilityDetails docAvailabilityDetails = doctorAvailabilityUpsertService.upsertDocAvailability(actor, req);
        return ResponseEntity.ok(docAvailabilityDetails);
    }

    @Operation(summary = "get doctor availability by doctor id")
    @GetMapping("/{doctorId}")
    public ResponseEntity<List<DoctorAvailabilityDetails>> getAvailabilityDetail(HttpServletRequest request, @PathVariable Long doctorId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<DoctorAvailabilityDetails> pregnancyDetails = doctorAvailService.getDoctorAvailabilityById(actor, doctorId);
        return ResponseEntity.ok(pregnancyDetails);
    }

}
