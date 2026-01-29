package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSumaryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryResponse;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/patients/obstetricsummary")
@RequiredArgsConstructor
public class PatientObsSummaryController {

    private final CurrentActorService currentActorService;
    private final ObstetricSummaryService obstetricSummaryService;
    private final ObstetricSummaryUpsertService obstetricSummaryUpsertService;

    @PostMapping
    public ResponseEntity<ObstetricSummaryDetails> createObsSummary(HttpServletRequest request, @RequestBody ObstetricSumaryReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        ObstetricSummaryDetails created = obstetricSummaryService.createObstetricSummary(actor, req);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "get obstetric summary by patientId")
    @GetMapping("/{patientId}")
    public ResponseEntity<ObstetricSummaryDetails> getObstetricSummaryDetail(HttpServletRequest request, @PathVariable String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        ObstetricSummaryDetails obsSummaryDetails = obstetricSummaryService.getObstetricSummaryById(actor,patientId);
        return ResponseEntity.ok(obsSummaryDetails);
    }


    // Update an existing role
    @PostMapping("/{patientId}/update")
    public ResponseEntity<ObstetricSummaryDetails> update(HttpServletRequest request, @PathVariable("patientId") String patientId, @RequestBody ObstetricSumaryReq req) {
        CurrentStaff staff = currentActorService.requireFromRequest(request);
        req.setPatientId(patientId);
        ObstetricSummaryDetails res = obstetricSummaryUpsertService.updateObstetricSummary(staff, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{patientId}/obstetric-summary")
    public ResponseEntity<ObstetricSummaryResponse> getObstetricSummary(
            @PathVariable String patientId) {

        return ResponseEntity.ok(
                obstetricSummaryService.getSummaryByPatientId(patientId)
        );
    }

}
