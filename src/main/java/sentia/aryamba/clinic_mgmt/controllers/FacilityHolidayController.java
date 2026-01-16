package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.FacilityHoliday;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidaySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.models.FacilityHolidayUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.services.FacilityHolidayServices;
import sentia.aryamba.clinic_mgmt.modules.facility_holiday.services.FacilityHolidayUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/facilityholiday")
@RequiredArgsConstructor
public class FacilityHolidayController {

    private final CurrentActorService currentStaffService;
    //    private final DoctorAvailService doctorAvailService;
    private final FacilityHolidayUpsertService facilityHolidayUpsertService;
    private final FacilityHolidayServices facilityHolidayServices;


    @PostMapping
    @Operation(summary = "Create Facility Holiday", description = "Create a new Facility Holiday")
    public ResponseEntity<List<FacilityHolidayDetails>> createFacilityHoliday(HttpServletRequest request, @Valid @RequestBody FacilityHolidayUpsertReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<FacilityHolidayDetails> facilityHolidayDetails = facilityHolidayUpsertService.upsertFacilityHoliday(actor, req);
        return ResponseEntity.ok(facilityHolidayDetails);
    }

    /*@PostMapping("/{holidayId}/cancel")
    @Operation(summary = "Cancel Holiday", description = "Cancel a holiday with reason")
    public ResponseEntity<List<FacilityHolidayDetails>> cancelHoliday(HttpServletRequest request, @PathVariable("facilityId") Long facilityId,
                                                                @PathVariable("branchId") Long branchId, @PathVariable("transId") Long transId,
                                                                @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var patientDetails = facilityHolidayUpsertService.cancelHoliDay(actor, facilityId,branchId,transId ,req.getReason());
        return ResponseEntity.ok(patientDetails);
    }*/

    @PostMapping("/{facilityId}/{branchId}/{transId}/cancel")
    @Operation(summary = "Cancel Holiday", description = "Cancel a holiday")
    public ResponseEntity<List<FacilityHolidayDetails>> cancelHoliday(HttpServletRequest request, @PathVariable("facilityId") Long facilityId,
                                                                      @PathVariable("branchId") Long branchId, @PathVariable("transId") Long transId
                                                                     ) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        var facilityHolidayDetails = facilityHolidayUpsertService.cancelHoliDay(actor, facilityId,branchId,transId);
        return ResponseEntity.ok(facilityHolidayDetails);
    }

    @Operation(summary = "get facility holidays by doctorId")
    @GetMapping("/{facilityId}")
    public ResponseEntity<List<FacilityHolidayDetails>> getFacilityHolidays(HttpServletRequest request, @PathVariable Long facilityId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<FacilityHolidayDetails> facilityHolidayDetails = facilityHolidayServices.getFacilityHolidayById(actor, facilityId);
        return ResponseEntity.ok(facilityHolidayDetails);
    }

    @Operation(summary = "get facility holidays by doctorId with search")
    @PostMapping("/{facilityId}")
    public ResponseEntity<PageResponse<FacilityHolidayDetails>> getFacilityHolidays(
            HttpServletRequest httpRequest,
            @PathVariable Long facilityId,
            @RequestBody FacilityHolidaySearchRequest request
    ) {

        CurrentStaff actor = currentStaffService.requireFromRequest(httpRequest);

        Page<FacilityHoliday> page =
                facilityHolidayServices.searchReports(facilityId, request);

        PageResponse<FacilityHolidayDetails> response =
                new PageResponse<>(
                        page.getContent()
                                .stream()
                                .map(FacilityHolidayDetails::toDTO)
                                .toList(),
                        page.getNumber(),
                        page.getSize(),
                        page.getTotalElements(),
                        page.getTotalPages(),
                        page.isLast()
                );

        return ResponseEntity.ok(response);
    }


    @Operation(summary = "get facility holiday details by facility id and holiday id")
    @GetMapping("/{facilityId}/{transId}")
    public ResponseEntity<List<FacilityHolidayDetails>> getVisitDetail(HttpServletRequest request, @PathVariable Long facilityId, @PathVariable Integer transId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<FacilityHolidayDetails> completeVisitDetailsDTO =  facilityHolidayServices.getFacilityHolidayDetailsById(actor,facilityId,transId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }

   /*


    // Update an existing availability
    @PostMapping("/{doctorId}/{availabilityId}/update")
    public ResponseEntity<DoctorAvailabilityDetails> update(HttpServletRequest request, @PathVariable("patientId") Long doctorId, @PathVariable Long availabilityId, @RequestBody DoctorAvailabilityUpsertReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        req.setDoctorId(doctorId);
        req.setDoctorAvailabilityId(availabilityId);
        DoctorAvailabilityDetails res = doctorAvailabilityUpsertService.upsertDocAvailability(staff, req);
        return ResponseEntity.ok(res);
    }*/
}
