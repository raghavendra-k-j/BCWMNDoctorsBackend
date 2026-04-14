package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryRes;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.VisitCategoryMedHistorySummary;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.QueryPatientMedHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.PatientMedHistoryPersistApi;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.PatientDrugAllergiesApi;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.QueryPatientMedHistoryApi;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.VisitCategoryMedHistorySummaryApi;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services.VisitPrescriptionSummaryApi;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.VisitPrescriptionSummary;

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
    private final PatientDrugAllergiesApi patientDrugAllergiesApi;
    private final QueryPatientMedHistoryApi queryPatientMedHistoryApi;
    private final VisitCategoryMedHistorySummaryApi visitCategoryMedHistorySummaryApi;
    private final VisitPrescriptionSummaryApi visitPrescriptionSummaryApi;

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
        patientMedHistoryPersistApi.upsertBatchInSelfContainedTxn(reqs,staff);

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
    @GetMapping("/visit-category-summary/{patientId}/{visitCategory}/{medHistoryCategory}")
    @Operation(summary = "Query summary of patient medical history records for a given visit category and medical history category. Returns count of records for each item in the category.")
    public ResponseEntity<List<VisitCategoryMedHistorySummary>> queryVisitCategoryMedHistorySummary(
            HttpServletRequest request,
            @PathVariable String patientId,
            @PathVariable VisitCategory visitCategory,
            @PathVariable MedHistoryCategory medHistoryCategory,
            @RequestParam(required = false) Long excludeVisitId
    ) {
        currentActorService.requireStaffFromRequest(request);
        List<VisitCategoryMedHistorySummary> result = visitCategoryMedHistorySummaryApi.queryVisitCategoryMedHistorySummary(
                patientId,
                visitCategory,
                medHistoryCategory,
                excludeVisitId
        );
        return ResponseEntity.ok(result);
    }
    //#endregion

    //#region Prescription Summary
    @GetMapping("/prescription-summary/{patientId}")
    @Operation(summary = "Query summary of patient prescriptions aggregated by visit")
    public ResponseEntity<List<VisitPrescriptionSummary>> queryPrescriptionSummary(
            HttpServletRequest request,
            @PathVariable String patientId,
            @RequestParam(required = true) Long excludeVisitId
    ) {
        currentActorService.requireStaffFromRequest(request);
        List<VisitPrescriptionSummary> result = visitPrescriptionSummaryApi.queryPrescriptionSummary(patientId, excludeVisitId);
        return ResponseEntity.ok(result);
    }
    //#endregion

    //#region Drug Allergies
    @GetMapping("/drug-allergies/{patientId}")
    @Operation(summary = "Get deduplicated formatted patient drug allergies across obstetrics and the latest gynae visit snapshot")
    public ResponseEntity<List<String>> getDrugAllergies(
            HttpServletRequest request,
            @PathVariable String patientId
    ) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        List<String> result = patientDrugAllergiesApi.getPatientDrugAllergies(
                staff.getFacilityId(),
                patientId
        );
        return ResponseEntity.ok(result);
    }
    //#endregion
}
