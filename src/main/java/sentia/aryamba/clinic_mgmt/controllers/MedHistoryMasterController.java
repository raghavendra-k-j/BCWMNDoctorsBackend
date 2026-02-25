package sentia.aryamba.clinic_mgmt.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.MedHistoryMasterNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.MedHistoryMasterOptionDuplicateException;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.MedHistoryMasterUpsertException;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterListItem;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.QueryMedHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.QueryMedicalHistoryMasterService;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.UpsertMedicalHistoryMasterApi;

/**
 * Medical History Master Controller
 * <p>
 * Code Review: COMPLETED
 */
@RestController
@RequestMapping("/med-history-master")
@RequiredArgsConstructor
@Tag(name = "Medical History Master")
@Validated
public class MedHistoryMasterController {

    private final CurrentActorService currentActorService;
    private final UpsertMedicalHistoryMasterApi upsertMedicalHistoryMasterApi;
    private final QueryMedicalHistoryMasterService queryMedicalHistoryMasterService;

    //#region Create & Update

    @PostMapping
    @Operation(summary = "Create a new medical history master")
    public ResponseEntity<MedHistoryMasterDetails> createMedHistoryMaster(
            HttpServletRequest request,
            @Valid @RequestBody MedHistoryMasterUpsertReq req
    ) throws MedHistoryMasterUpsertException, MedHistoryMasterOptionDuplicateException {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        MedHistoryMasterDetails details = upsertMedicalHistoryMasterApi.upsert(staff.getId(), staff.getFacilityId(), req);
        return ResponseEntity.ok(details);
    }

    @PostMapping("/{medHistoryMasterId}")
    @Operation(summary = "Update an existing medical history master")
    public ResponseEntity<MedHistoryMasterDetails> updateMedHistoryMaster(
            HttpServletRequest request,
            @PathVariable Long medHistoryMasterId,
            @Valid @RequestBody MedHistoryMasterUpsertReq req
    ) throws MedHistoryMasterUpsertException, MedHistoryMasterOptionDuplicateException {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        req.setMedHistoryMasterId(medHistoryMasterId);
        MedHistoryMasterDetails details = upsertMedicalHistoryMasterApi.upsert(staff.getId(), staff.getFacilityId(), req);
        return ResponseEntity.ok(details);
    }

    //#endregion

    //#region Deactivate
    @PostMapping("/{medHistoryMasterId}/deactivate")
    @Operation(summary = "Deactivate a medical history master")
    public ResponseEntity<Void> deactivateMedHistoryMaster(
            HttpServletRequest request,
            @PathVariable Long medHistoryMasterId,
            @Valid @RequestBody DeactivateEntityReq req) throws MedHistoryMasterNotFoundException {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        upsertMedicalHistoryMasterApi.deactivate(staff.getId(), staff.getFacilityId(), medHistoryMasterId, req.getReason());
        return ResponseEntity.ok().build();
    }

    //#endregion

    //#region Query & Details

    @PostMapping("/query")
    @Operation(summary = "Query medical history masters with pagination")
    public ResponseEntity<PagedRes<MedHistoryMasterListItem>> queryMedHistoryMasters(
            HttpServletRequest request,
            @RequestBody(required = false) QueryMedHistoryReq req
    ) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        PagedRes<MedHistoryMasterListItem> result = queryMedicalHistoryMasterService.queryMedicalHistoryMaster(staff, req);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{medHistoryMasterId}")
    @Operation(summary = "Get medical history master details by ID")
    public ResponseEntity<MedHistoryMasterDetails> getMedHistoryMasterDetails(
            HttpServletRequest request,
            @PathVariable Long medHistoryMasterId
    ) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        return ResponseEntity.ok(queryMedicalHistoryMasterService.getMedicalHistoryMasterDetails(staff, medHistoryMasterId));
    }

    @GetMapping("/max-display-order/{category}")
    @Operation(summary = "Get the maximum display order for a given category")
    public ResponseEntity<Integer> getMaxDisplayOrder(
            HttpServletRequest request,
            @PathVariable MedHistoryCategory category
    ) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        int maxOrder = upsertMedicalHistoryMasterApi.getMaxDisplayOrder(staff.getFacilityId(), category);
        return ResponseEntity.ok(maxOrder);
    }
    //#endregion
}
