package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctormgnt.service.DoctorService;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.time.LocalDate;

@RestController
@RequestMapping("/v2/patients")
@RequiredArgsConstructor
@Tag(name = "Doctor Management", description = "Operations related to patient management")
public class DoctorManagementController {

    private final CurrentActorService currentActorService;
    private final DoctorService dotorFeeService;
//    private final DoctorFeeUpsertService doctorFeeUpsertService;
/*
    @PostMapping
    @Operation(summary = "Create Patient", description = "Create a new patient record")
    public ResponseEntity<DoctorConsultationFeeDetails> createDoctorFee(HttpServletRequest request, @Valid @RequestBody CreateDoctorFeeReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        DoctorConsultationFeeDetails doctorFeeDetails = doctorFeeUpsertService.upsertPatient(actor, req);
        return ResponseEntity.ok(doctorFeeDetails);
    }*/


//    @GetMapping("/{doctorId}/fee-history")
//    public ResponseEntity<?> getFeeHistory(
//            @PathVariable Long doctorId,
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(required = false) LocalDate from,
//            @RequestParam(required = false) LocalDate to) {
//
//        if (from != null && to != null) {
//            return ResponseEntity.ok(dotorFeeService.getFeeHistory(doctorId, from, to, page, size));
//        }
//
//        return ResponseEntity.ok(dotorFeeService.getFeeHistory(doctorId, page, size));
//    }





}
