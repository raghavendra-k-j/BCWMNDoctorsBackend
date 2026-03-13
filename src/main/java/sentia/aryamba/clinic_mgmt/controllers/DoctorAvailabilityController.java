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
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.CompleteVisitDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitHistoryUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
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

    @Operation(summary = "get availability details by doctor id and availability id")
    @GetMapping("/{doctorId}/{availabilityId}")
    public ResponseEntity<DoctorAvailabilityDetails> getVisitDetail(HttpServletRequest request, @PathVariable Long doctorId, @PathVariable Integer availabilityId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        DoctorAvailabilityDetails completeVisitDetailsDTO =  doctorAvailService.getDoctorAvailabilityByAvailabilityId(actor,doctorId,availabilityId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }


    // Update an existing availability
    @PostMapping("/{doctorId}/{availabilityId}/update")
    public ResponseEntity<DoctorAvailabilityDetails> update(HttpServletRequest request, @PathVariable("doctorId") Long doctorId, @PathVariable Long availabilityId, @RequestBody DoctorAvailabilityUpsertReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        req.setDoctorId(doctorId);
        req.setDoctorAvailabilityId(availabilityId);
        DoctorAvailabilityDetails res = doctorAvailabilityUpsertService.upsertDocAvailability(staff, req);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{doctorId}/{availabilityId}/delete")
    @Operation(summary = "Delete doctor availability", description = "Delete doctor availability")
    public ResponseEntity<DoctorAvailabilityDetails> deleteDoctorAvailability(HttpServletRequest request, @PathVariable("doctorId") Long doctorId, @PathVariable("availabilityId") Long availabilityId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var doctorAvailabilityDetails = doctorAvailabilityUpsertService.deleteDoctorAvailability(actor, doctorId, availabilityId);
        return ResponseEntity.ok(doctorAvailabilityDetails);
    }
}
