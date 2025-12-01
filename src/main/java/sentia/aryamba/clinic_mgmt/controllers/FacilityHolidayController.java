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
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.services.FacilityHolidayUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

@RestController
@RequestMapping("/facilityholiday")
@RequiredArgsConstructor
public class FacilityHolidayController {

    private final CurrentStaffService currentStaffService;
    //    private final DoctorAvailService doctorAvailService;
    private final FacilityHolidayUpsertService facilityHolidayUpsertService;

    @PostMapping
    @Operation(summary = "Create Facility Holiday", description = "Create a new Facility Holiday")
    public ResponseEntity<FacilityHolidayDetails> createFacilityHoliday(HttpServletRequest request, @Valid @RequestBody FacilityHolidayUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        FacilityHolidayDetails docAvailabilityDetails = facilityHolidayUpsertService.upsertFacilityHoliday(actor, req);
        return ResponseEntity.ok(docAvailabilityDetails);
    }
}
