package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.services.DoctorNonWorkingDaysService;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.services.FacilityHolidayServices;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.services.FacilityHolidayUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.List;

@RestController
@RequestMapping("/facilityholiday")
@RequiredArgsConstructor
public class FacilityHolidayController {

    private final CurrentStaffService currentStaffService;
    //    private final DoctorAvailService doctorAvailService;
    private final FacilityHolidayUpsertService facilityHolidayUpsertService;
    private final FacilityHolidayServices facilityHolidayServices;


    @PostMapping
    @Operation(summary = "Create Facility Holiday", description = "Create a new Facility Holiday")
    public ResponseEntity<List<FacilityHolidayDetails>> createFacilityHoliday(HttpServletRequest request, @Valid @RequestBody FacilityHolidayUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<FacilityHolidayDetails> docAvailabilityDetails = facilityHolidayUpsertService.upsertFacilityHoliday(actor, req);
        return ResponseEntity.ok(docAvailabilityDetails);
    }

    /*@PostMapping("/{holidayId}/cancel")
    @Operation(summary = "Cancel Holiday", description = "Cancel a holiday with reason")
    public ResponseEntity<List<FacilityHolidayDetails>> cancelHoliday(HttpServletRequest request, @PathVariable("facilityId") Long facilityId,
                                                                @PathVariable("branchId") Long branchId, @PathVariable("transId") Long transId,
                                                                @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        var patientDetails = facilityHolidayUpsertService.cancelHoliDay(actor, facilityId,branchId,transId ,req.getReason());
        return ResponseEntity.ok(patientDetails);
    }*/

    @PostMapping("/{holidayId}/cancel")
    @Operation(summary = "Cancel Holiday", description = "Cancel a holiday with reason")
    public ResponseEntity<List<FacilityHolidayDetails>> cancelHoliday(HttpServletRequest request, @PathVariable("facilityId") Long facilityId,
                                                                      @PathVariable("branchId") Long branchId, @PathVariable("transId") Long transId
                                                                     ) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        var patientDetails = facilityHolidayUpsertService.cancelHoliDay(actor, facilityId,branchId,transId);
        return ResponseEntity.ok(patientDetails);
    }

    @Operation(summary = "get non working days by doctorId")
    @GetMapping("/{facilityId}")
    public ResponseEntity<List<FacilityHolidayDetails>> getFacilityHolidays(HttpServletRequest request, @PathVariable Long facilityId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<FacilityHolidayDetails> pregnancyDetails = facilityHolidayServices.getNonWorkingDaysById(actor, facilityId);
        return ResponseEntity.ok(pregnancyDetails);
    }
}
