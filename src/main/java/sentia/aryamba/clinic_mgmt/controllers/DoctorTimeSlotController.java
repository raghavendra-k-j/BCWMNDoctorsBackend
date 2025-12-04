package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotCancelResponse;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotDetails;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotReq;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.services.DoctorTimeSlotUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSumaryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.List;

@RestController
@RequestMapping("/doctor/timeslots")
@RequiredArgsConstructor
public class DoctorTimeSlotController {

    private final CurrentStaffService currentStaffService;
    private final TimeSlotGenerationService timeSlotGenerationService;
    private final DoctorTimeSlotUpsertService dotorTimeSlotUpsertService;


    // Update an existing role
    @PostMapping("/{slotId}/cancelappointment")
    public ResponseEntity<List<DoctorTimeSlotCancelResponse>> update(HttpServletRequest request, @PathVariable("slotId") List<Long> slotId) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        List<DoctorTimeSlotCancelResponse> res = dotorTimeSlotUpsertService.cancelAppointments(staff,slotId);
        return ResponseEntity.ok(res);
    }
}
