package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityUpdateReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityDetailsService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityLogoService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;

@RestController
@RequestMapping("/v2/facilities")
@RequiredArgsConstructor
@Tag(name = "Facility Management", description = "Operations related to facility settings and details")
public class FacilityMgmtController {

    private final CurrentStaffService currentStaffService;
    private final StaffAccessService staffAccessService;
    private final FacilityDetailsService facilityDetailsService;
    private final FacilityUpsertService facilityUpsertService;
    private final FacilityLogoService facilityLogoService;

    @GetMapping("/{facilityId}")
    @Operation(summary = "Get facility details", description = "Get facility details by facility ID")
    public ResponseEntity<FacilityDetails> getFacilityDetails(HttpServletRequest request, @PathVariable("facilityId") Long facilityId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        FacilityDetails details = facilityDetailsService.buildFacilityDetailsFromId(actor, facilityId);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{facilityId}")
    @Operation(summary = "Update facility details", description = "Update facility details by facility ID")
    public ResponseEntity<FacilityDetails> updateFacility(HttpServletRequest request, @PathVariable("facilityId") Long facilityId, @Valid @RequestBody FacilityUpdateReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        staffAccessService.ensureAuthorized(actor);
        FacilityDetails updated = facilityUpsertService.updateFacility(actor, facilityId, req);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{facilityId}/logo")
    @Operation(summary = "Update Facility Logo", description = "Upload or delete facility logo")
    public ResponseEntity<FacilityDetails> updateLogo(HttpServletRequest request, @PathVariable("facilityId") Long facilityId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        staffAccessService.ensureAuthorized(actor);
        var updated = facilityLogoService.updateLogo(actor, facilityId, file);
        return ResponseEntity.ok(updated);
    }
}
