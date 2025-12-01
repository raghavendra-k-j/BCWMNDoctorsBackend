/*
package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.TimeSlotGenerationService;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotDetails;
import sentia.aryamba.clinic_mgmt.modules.doctortimeslots.models.DoctorTimeSlotReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSumaryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

@RestController
@RequestMapping("/doctor/timeslots")
@RequiredArgsConstructor
public class DoctorTimeSlotController {

    private final CurrentStaffService currentStaffService;
    private final TimeSlotGenerationService timeSlotGenerationService;
    private final ObstetricSummaryUpsertService obstetricSummaryUpsertService;


    // Update an existing role
    @PostMapping("/{patientId}/update")
    public ResponseEntity<DoctorTimeSlotDetails> update(HttpServletRequest request, @PathVariable("slotId") Long slotId, @RequestBody DoctorTimeSlotReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setSlotId(slotId);
        DoctorTimeSlotDetails res = obstetricSummaryUpsertService.updateObstetricSummary(staff, req);
        return ResponseEntity.ok(res);
    }
}
*/
