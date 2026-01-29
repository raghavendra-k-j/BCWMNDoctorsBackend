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
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchDetails;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchListItem;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.BranchUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.models.QueryBranchesReq;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.service.BranchDetailsService;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.service.BranchUpsertService;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.service.QueryBranchesService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/facilities/{facilityId}/branches")
@Tag(name = "Facility Branch Management")
@Validated
public class BranchesController {

    private final CurrentActorService currentActorService;
    private final BranchUpsertService branchUpsertService;
    private final QueryBranchesService queryBranchesService;
    private final BranchDetailsService branchDetailsService;

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/create")
    @Operation(summary = "Create a new branch")
    public ResponseEntity<BranchDetails> createBranch(HttpServletRequest servletRequest, @PathVariable Long facilityId,
                                                      @Valid @RequestBody BranchUpsertReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(servletRequest);
        req.setFacilityId(facilityId);
        BranchDetails details = branchUpsertService.createBranch(actor, req);
        return ResponseEntity.ok(details);
    }

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/{branchId}/update")
    @Operation(summary = "Update an existing branch")
    public ResponseEntity<BranchDetails> updateBranch(HttpServletRequest request,
                                                      @PathVariable Long facilityId,
                                                      @PathVariable Long branchId,
                                                      @Valid @RequestBody BranchUpsertReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        req.setBranchId(branchId);
        req.setFacilityId(facilityId);
        BranchDetails details = branchUpsertService.updateBranch(actor, req);
        return ResponseEntity.ok(details);
    }

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/{branchId}/deactivate")
    @Operation(summary = "Deactivate an existing branch")
    public ResponseEntity<BranchDetails> deactivateBranch(HttpServletRequest request,
                                                          @PathVariable Long facilityId,
                                                          @PathVariable Long branchId,
                                                          @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        BranchDetails details = branchUpsertService.deactivateBranch(actor, facilityId, branchId, req);
        return ResponseEntity.ok(details);
    }

    /**
     * Code Review: COMPLETED
     */
    @PostMapping("/query")
    @Operation(summary = "Query branches")
    public ResponseEntity<PagedRes<BranchListItem>> queryBranches(@PathVariable Long facilityId,
                                                                  @Valid @RequestBody(required = false) QueryBranchesReq req) {
        if (req == null) req = new QueryBranchesReq();
        req.setFacilityId(facilityId);
        PagedRes<BranchListItem> result = queryBranchesService.queryBranches(req);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{branchId}")
    @Operation(summary = "Get branch details")
    public ResponseEntity<BranchDetails> getBranchDetails(HttpServletRequest request,
                                                          @PathVariable Long facilityId,
                                                          @PathVariable Long branchId) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        BranchDetails details = branchDetailsService.getBranchDetailsById(actor, facilityId, branchId);
        return ResponseEntity.ok(details);
    }

    @PostMapping("/{branchId}/logo")
    @Operation(summary = "Upload branch logo")
    public ResponseEntity<String> uploadLogo(HttpServletRequest request,
                                             @PathVariable Long facilityId,
                                             @PathVariable Long branchId,
                                             @RequestParam("file") MultipartFile file) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        String relativePath = branchUpsertService.uploadLogo(actor, facilityId, branchId, file);
        return ResponseEntity.ok(relativePath);
    }

}
