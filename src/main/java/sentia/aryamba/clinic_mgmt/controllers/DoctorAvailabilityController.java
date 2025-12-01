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
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.DoctorAvailabilityUpsertService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.CurrentPregnancyService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.CurrentPregnancyUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

@RestController
@RequestMapping("/doctor/availability")
@RequiredArgsConstructor
public class DoctorAvailabilityController {

    private final CurrentStaffService currentStaffService;
//    private final DoctorAvailService doctorAvailService;
    private final DoctorAvailabilityUpsertService doctorAvailabilityUpsertService;

    @PostMapping
    @Operation(summary = "Create Doctor Availability", description = "Create a new Doctor Availability")
    public ResponseEntity<DoctorAvailabilityDetails> createDoctorNonWorkingDays(HttpServletRequest request, @Valid @RequestBody DoctorAvailabilityUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        DoctorAvailabilityDetails docAvailabilityDetails = doctorAvailabilityUpsertService.upsertDocAvailability(actor, req);
        return ResponseEntity.ok(docAvailabilityDetails);
    }
}
