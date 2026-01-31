package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityListItem;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.QueryFacilitiesReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.UpsertFacilityReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityUpsertPolicy;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityRes;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityDeactivateService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityUpdateService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.QueryFacilitiesService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityPolicyService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.CreateFacilityService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/facilities")
@Tag(name = "Facility Management")
@Validated
public class FacilitiesController {

    private final QueryFacilitiesService queryFacilitiesService;
    private final FacilityUpdateService facilityUpdateService;
    private final FacilityDeactivateService facilityDeactivateService;
    private final CurrentActorService currentActorService;
    private final FacilityPolicyService facilityPolicyService;
    private final CreateFacilityService createFacilityService;

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/query")
    @Operation(summary = "Query facilities")
    public ResponseEntity<PagedRes<FacilityListItem>> queryFacilities(HttpServletRequest servletRequest, @Valid @RequestBody(required = false) QueryFacilitiesReq req) {
        if (req == null) req = new QueryFacilitiesReq();
        CurrentStaff actor = currentActorService.requireStaffFromRequest(servletRequest);
        PagedRes<FacilityListItem> result = queryFacilitiesService.queryFacilities(actor, req);
        return ResponseEntity.ok(result);
    }

    /**
     * Code Review: COMPLETED
     */
    @GetMapping("/{facilityId}")
    @Operation(summary = "Get facility details")
    public ResponseEntity<FacilityDetails> getFacilityDetails(HttpServletRequest request,
                                                              @PathVariable Long facilityId) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        FacilityDetails details = queryFacilitiesService.getFacilityDetails(actor, facilityId);
        return ResponseEntity.ok(details);
    }

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/{facilityId}/update")
    @Operation(summary = "Update facility")
    public ResponseEntity<FacilityDetails> updateFacility(HttpServletRequest request,
                                                          @PathVariable Long facilityId,
                                                          @Valid @RequestBody UpsertFacilityReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        req.setFacilityId(facilityId);
        FacilityDetails details = facilityUpdateService.updateFacility(actor, req);
        return ResponseEntity.ok(details);
    }

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/{facilityId}/logo")
    @Operation(summary = "Upload facility logo")
    public ResponseEntity<FacilityDetails> uploadLogo(HttpServletRequest request,
                                                      @PathVariable Long facilityId,
                                                      @RequestParam("file") MultipartFile file) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        FacilityDetails details = facilityUpdateService.uploadLogo(actor, facilityId, file);
        return ResponseEntity.ok(details);
    }

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/{facilityId}/logo/remove")
    @Operation(summary = "Remove facility logo")
    public ResponseEntity<FacilityDetails> removeLogo(HttpServletRequest request,
                                                      @PathVariable Long facilityId) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        FacilityDetails details = facilityUpdateService.removeLogo(actor, facilityId);
        return ResponseEntity.ok(details);
    }

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/{facilityId}/deactivate")
    @Operation(summary = "Deactivate an existing facility")
    public ResponseEntity<FacilityDetails> deactivateFacility(HttpServletRequest request,
                                                              @PathVariable Long facilityId,
                                                              @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        FacilityDetails details = facilityDeactivateService.deactivateFacility(actor, facilityId, req);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/upsert-policy")
    @Operation(summary = "Get facility upsert policy")
    public ResponseEntity<FacilityUpsertPolicy> getUpsertPolicy() {
        FacilityUpsertPolicy policy = facilityPolicyService.getFacilityUpsertPolicy();
        return ResponseEntity.ok(policy);
    }

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/create")
    @Operation(summary = "Create a new facility")
    public ResponseEntity<CreateFacilityRes> createFacility(@Valid @RequestBody CreateFacilityReq req) {
        CreateFacilityRes result = createFacilityService.createFacility(req);
        return ResponseEntity.ok(result);
    }
}
