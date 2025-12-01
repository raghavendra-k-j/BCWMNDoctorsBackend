package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DoctorNonWorkingDaysUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

@RestController
@RequestMapping("/doctor/nonworkingdays")
@RequiredArgsConstructor
public class DoctorNonWorkingDaysController {

    private final CurrentStaffService currentStaffService;
    //    private final DoctorAvailService doctorAvailService;
    private final DoctorNonWorkingDaysUpsertService doctorAvailabilityUpsertService;

    @PostMapping
    @Operation(summary = "Create Doctor non working days", description = "Create new Doctor non working days")
    public ResponseEntity<DoctorNonworkingDaysDetails> createDoctorNonWorkingDay(HttpServletRequest request, @Valid @RequestBody DoctorNonWorkingDaysUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorNonworkingDaysDetails doctorNonworkingDaysDetails = doctorAvailabilityUpsertService.upsertDocNonWorkingDays(actor, req);
        return ResponseEntity.ok(doctorNonworkingDaysDetails);
    }
}
