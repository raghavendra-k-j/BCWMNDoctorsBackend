package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.CreateDoctorFeeReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.DoctorFeeDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.DoctorFeeService;

@RestController
@RequestMapping("/v2/patients")
@RequiredArgsConstructor
@Tag(name = "Patient Management", description = "Operations related to patient management")
public class DoctorManagementController {

    private final CurrentStaffService currentStaffService;
    private final DoctorFeeService dotorFeeService;
//    private final DoctorFeeUpsertService doctorFeeUpsertService;
/*
    @PostMapping
    @Operation(summary = "Create Patient", description = "Create a new patient record")
    public ResponseEntity<DoctorFeeDetails> createDoctorFee(HttpServletRequest request, @Valid @RequestBody CreateDoctorFeeReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorFeeDetails doctorFeeDetails = doctorFeeUpsertService.upsertPatient(actor, req);
        return ResponseEntity.ok(doctorFeeDetails);
    }*/


}
