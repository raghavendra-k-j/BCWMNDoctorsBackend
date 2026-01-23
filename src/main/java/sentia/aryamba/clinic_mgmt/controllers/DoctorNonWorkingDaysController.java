package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DoctorNonWorkingDaysService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DoctorNonWorkingDaysUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/doctor/nonworkingdays")
@RequiredArgsConstructor
public class DoctorNonWorkingDaysController {

    private final CurrentActorService currentActorService;
    private final DoctorNonWorkingDaysService doctorNonWorkingDaysService;
    private final DoctorNonWorkingDaysUpsertService doctorNonWorkingDaysUpsertService;

    @PostMapping
    @Operation(summary = "Create Doctor non working days", description = "Create new Doctor non working days")
    public ResponseEntity<List<DoctorNonworkingDaysDetails>> createDoctorNonWorkingDay(HttpServletRequest request, @Valid @RequestBody DoctorNonWorkingDaysUpsertReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<DoctorNonworkingDaysDetails> doctorNonworkingDaysDetails = doctorNonWorkingDaysUpsertService.upsertDocNonWorkingDays(actor, req);
        return ResponseEntity.ok(doctorNonworkingDaysDetails);
    }

    @Operation(summary = "get non working days by doctorId")
    @GetMapping("/{doctorId}")
    public ResponseEntity<List<DoctorNonworkingDaysDetails>> getDoctorNonWorkingDays(HttpServletRequest request, @PathVariable Long doctorId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<DoctorNonworkingDaysDetails> doctorNonWorkingDaysDetails = doctorNonWorkingDaysService.getNonWorkingDaysById(actor, doctorId);
        return ResponseEntity.ok(doctorNonWorkingDaysDetails);
    }
/*
    @PostMapping("/{doctorId}/{batchId}/cancel")
    @Operation(summary = "Cancel Doctor Non Working Days", description = "Cancel Doctor Non Working Days with reason")
    public ResponseEntity<List<DoctorNonworkingDaysDetails>> cancelDoctorNonWorkingDay(HttpServletRequest request, @PathVariable("doctorId") Long doctorId, @PathVariable("batchId") Long batchId, @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var patientDetails = doctorNonWorkingDaysService.cancelDoctorNonWorkingDay(actor, doctorId, batchId, req.getReason());
        return ResponseEntity.ok(patientDetails);
    }*/



    @PostMapping("/{doctorId}/{batchId}/cancel")
    @Operation(summary = "Cancel Doctor Non Working Days", description = "Cancel Doctor Non Working Days with reason")
    public ResponseEntity<List<DoctorNonworkingDaysDetails>> cancelDoctorNonWorkingDay(HttpServletRequest request, @PathVariable("doctorId") Long doctorId, @PathVariable("batchId") Long batchId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var nonworkingDaysDetails = doctorNonWorkingDaysService.cancelDoctorNonWorkingDay(actor, doctorId, batchId);
        return ResponseEntity.ok(nonworkingDaysDetails);
    }

    @Operation(summary = "get Doctor Non Working Days details by doctor id and leave id")
    @GetMapping("/{doctorId}/{batchId}")
    public ResponseEntity<List<DoctorNonworkingDaysDetails>> getNonWorkingDayDetails(HttpServletRequest request, @PathVariable Long doctorId, @PathVariable Long batchId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<DoctorNonworkingDaysDetails> completeVisitDetailsDTO =  doctorNonWorkingDaysService.getNonWorkingDaysByDoctorIdAndId(actor,doctorId,batchId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }


    // Update an existing Doctor Non Working Days
    @PostMapping("/{doctorId}/{leaveId}/update")
    public ResponseEntity<List<DoctorNonworkingDaysDetails>> update(HttpServletRequest request, @PathVariable("patientId") Long doctorId, @PathVariable Long availabilityId, @RequestBody DoctorNonWorkingDaysUpsertReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        req.setDoctorId(doctorId);
        req.setDoctorNonworkingDaysId(availabilityId);
        List<DoctorNonworkingDaysDetails> res = doctorNonWorkingDaysUpsertService.upsertDocNonWorkingDays(staff, req);
        return ResponseEntity.ok(res);
    }

}
