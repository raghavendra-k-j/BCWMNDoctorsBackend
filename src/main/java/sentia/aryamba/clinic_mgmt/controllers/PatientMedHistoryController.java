package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.*;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.PatientMedHistoryPersistApi;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.QueryPatientMedHistoryApi;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.QueryVisitMedHistoryApi;

import java.util.List;

/**
 * Patient Medical History Controller
 * Exposes APIs for upserting and querying patient medical history records.
 * <p>
 * Code Review: COMPLETED
 */
@RestController
@RequestMapping("/patient-med-history")
@RequiredArgsConstructor
@Tag(name = "Patient Medical History")
@Validated
public class PatientMedHistoryController {

    private final CurrentActorService currentActorService;
    private final PatientMedHistoryPersistApi patientMedHistoryPersistApi;
    private final QueryPatientMedHistoryApi queryPatientMedHistoryApi;
    private final QueryVisitMedHistoryApi queryVisitMedHistoryApi;

    //#region Batch Upsert
    @PostMapping("/batch-upsert")
    @Operation(summary = "Batch upsert patient medical history records across multiple categories. Returns updated records for all categories.")
    public ResponseEntity<List<PatientMedHistoryRes>> batchUpsert(
            HttpServletRequest request,
            @Valid @RequestBody List<@Valid PatientMedHistoryUpsertReq> reqs
    ) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        // Update the incoming request with actor and facility information
        reqs.forEach(req -> {
            req.setActorId(staff.getId());
            req.setFacilityId(staff.getFacilityId());
        });

        // Perform upsert
        patientMedHistoryPersistApi.upsertBatchInSelfContainedTxn(reqs);

        // After upsert, fetch updated records for all categories involved in the request
        List<PatientMedHistoryRes> results = reqs.stream()
                .map(req -> queryPatientMedHistoryApi.queryPatientMedHistory(staff.getFacilityId(), new QueryPatientMedHistoryReq(
                        req.getPatientId(),
                        req.getVisitCategory(),
                        req.getPregnancyEpisodeId(),
                        req.getVisitId(),
                        req.getCategory()
                )))
                .toList();
        return ResponseEntity.ok(results);
    }

    //#endregion

    //#region Query
    @PostMapping("/query")
    @Operation(summary = "Query patient medical history by category and context")
    public ResponseEntity<PatientMedHistoryRes> queryPatientMedHistory(
            HttpServletRequest request,
            @Valid @RequestBody QueryPatientMedHistoryReq req
    ) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        PatientMedHistoryRes result = queryPatientMedHistoryApi.queryPatientMedHistory(staff.getFacilityId(), req);
        return ResponseEntity.ok(result);
    }
    //#endregion

    //#region Visit Summary
    @PostMapping("/visit-summary")
    @Operation(summary = "Query visit-level medical history summary grouped by visit")
    public ResponseEntity<List<PatientMedHistorySummaryList>> queryVisitMedHistorySummary(
            HttpServletRequest request,
            @Valid @RequestBody PatientMedHistorySummaryListReq req
    ) {
        currentActorService.requireStaffFromRequest(request);
        List<PatientMedHistorySummaryList> result = queryVisitMedHistoryApi.queryVisitMedHistorySummary(req);
        return ResponseEntity.ok(result);
    }
    //#endregion
}