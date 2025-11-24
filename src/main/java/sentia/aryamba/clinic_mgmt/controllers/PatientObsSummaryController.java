package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSumaryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

@RestController
@RequestMapping("/patients/obstetricsummary")
@RequiredArgsConstructor
public class PatientObsSummaryController {

    private final CurrentStaffService currentStaffService;
    private final ObstetricSummaryService obstetricSummaryService;
    private final ObstetricSummaryUpsertService obstetricSummaryUpsertService;

    @PostMapping
    public ResponseEntity<ObstetricSummaryDetails> createObsSummary(HttpServletRequest request, @RequestBody ObstetricSumaryReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        ObstetricSummaryDetails created = obstetricSummaryService.createObstetricSummary(actor, req);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "get obstetric summary by patientId")
    @GetMapping("/{patientId}")
    public ResponseEntity<ObstetricSummaryDetails> getObstetricSummaryDetail(HttpServletRequest request, @PathVariable Long patientId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        ObstetricSummaryDetails obsSummaryDetails = obstetricSummaryService.getObstetricSummaryById(actor,patientId);
        return ResponseEntity.ok(obsSummaryDetails);
    }


    // Update an existing role
    @PostMapping("/{patientId}/update")
    public ResponseEntity<ObstetricSummaryDetails> update(HttpServletRequest request, @PathVariable("patientId") Long patientId, @RequestBody ObstetricSumaryReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setPatientId(patientId);
        ObstetricSummaryDetails res = obstetricSummaryUpsertService.updateObstetricSummary(staff, req);
        return ResponseEntity.ok(res);
    }

}
