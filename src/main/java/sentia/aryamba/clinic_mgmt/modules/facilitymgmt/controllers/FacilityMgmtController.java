package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityDetailsService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityLogoService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityUpsertService;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.DeactivateEntityRequestPatientReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDTO;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/v2/facilities")
@RequiredArgsConstructor
@Tag(name = "Facility Management", description = "Operations related to facility settings and details")
public class FacilityMgmtController {

    private final CurrentActorService currentActorService;
    private final FacilityDetailsService facilityDetailsService;
    private final FacilityUpsertService facilityUpsertService;
    private final FacilityLogoService facilityLogoService;

    //#region Facility Details

    @GetMapping("/{facilityId}")
    @Operation(summary = "Get facility details")
    public ResponseEntity<FacilityDetails> getFacilityDetails(HttpServletRequest request, @PathVariable("facilityId") Long facilityId) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        FacilityDetails details = facilityDetailsService.buildFacilityDetailsFromId(actor, facilityId);
        return ResponseEntity.ok(details);
    }

    //#endregion


    //#region Facility Updates

    @PutMapping("/{facilityId}")
    @Operation(summary = "Update facility details")
    public ResponseEntity<FacilityDetails> updateFacility(HttpServletRequest request, @PathVariable("facilityId") Long facilityId, @Valid @RequestBody UpsertFacilityRequest req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
//        FacilityDetails updated = facilityUpsertService.updateFacility(actor, facilityId, req);
        req.setFacilityId(facilityId);
        FacilityDetails facilityDetails = facilityUpsertService.upsertFacility(actor, req);
        return ResponseEntity.ok(facilityDetails);
    }

    @PostMapping("/{facilityId}/logo")
    @Operation(summary = "Update Facility Logo")
    public ResponseEntity<FacilityDetails> updateLogo(HttpServletRequest request, @PathVariable("facilityId") Long facilityId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        var updated = facilityLogoService.updateLogo(actor, facilityId, file);
        return ResponseEntity.ok(updated);
    }
    //#endregion

    //    create facility
    @PostMapping
    @Operation(summary = "Create facility", description = "Create a new facility")
    public ResponseEntity<FacilityDetails> createFacility(HttpServletRequest request, @Valid @RequestBody UpsertFacilityRequest req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        FacilityDetails facilityDetails = facilityUpsertService.upsertFacility(actor, req);
        return ResponseEntity.ok(facilityDetails);
    }

    @Operation(summary = "Fetch facility with search & filters")
    @PostMapping("search")
    public ResponseEntity<PageResponse<FacilityListDTO>>
    getPatientUploadedReports(
            @RequestBody FacilitySearchRequest request
    ) {

        Page<FacilityEntity> page =
                facilityDetailsService.searchReports(request);

        PageResponse<FacilityListDTO> response =
                new PageResponse<>(
                        page.getContent()
                                .stream()
                                .map(FacilityListDTO::toDTO)
                                .toList(),
                        page.getNumber(),
                        page.getSize(),
                        page.getTotalElements(),
                        page.getTotalPages(),
                        page.isLast()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{facilityId}/delete")
    @Operation(summary = "Deactivate Notification channel", description = "Deactivate a Notification channel with a reason")
    public ResponseEntity<FacilityDetails> deactivateNotificationChannel(HttpServletRequest request, @PathVariable("facilityId") Long facilityId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var notificationChannelDetails = facilityDetailsService.deactivateNotificationChannel(actor, facilityId);
        return ResponseEntity.ok(notificationChannelDetails);
    }


}
