package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DoctorNonWorkingDaysService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DoctorNonWorkingDaysUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.List;

@RestController
@RequestMapping("/doctor/nonworkingdays")
@RequiredArgsConstructor
public class DoctorNonWorkingDaysController {

    private final CurrentStaffService currentStaffService;
        private final DoctorNonWorkingDaysService doctorNonWorkingDaysService;
    private final DoctorNonWorkingDaysUpsertService doctorAvailabilityUpsertService;

    @PostMapping
    @Operation(summary = "Create Doctor non working days", description = "Create new Doctor non working days")
    public ResponseEntity<DoctorNonworkingDaysDetails> createDoctorNonWorkingDay(HttpServletRequest request, @Valid @RequestBody DoctorNonWorkingDaysUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorNonworkingDaysDetails doctorNonworkingDaysDetails = doctorAvailabilityUpsertService.upsertDocNonWorkingDays(actor, req);
        return ResponseEntity.ok(doctorNonworkingDaysDetails);
    }

    @Operation(summary = "get pregnancy by doctorId")
    @GetMapping("/{doctorId}")
    public ResponseEntity<List<DoctorNonworkingDaysDetails>> getDoctorNonWorkingDays(HttpServletRequest request, @PathVariable Long doctorId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<DoctorNonworkingDaysDetails> pregnancyDetails = doctorNonWorkingDaysService.getPregnancyById(actor, doctorId);
        return ResponseEntity.ok(pregnancyDetails);
    }

}
