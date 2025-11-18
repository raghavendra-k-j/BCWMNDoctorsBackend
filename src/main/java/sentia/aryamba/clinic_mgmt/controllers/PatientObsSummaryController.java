package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.ObsSummaryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSumaryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricSummaryService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.Optional;

@RestController
@RequestMapping("/patients/obstetricsummary")
@RequiredArgsConstructor
public class PatientObsSummaryController {

    private final CurrentStaffService currentStaffService;
    private final ObstetricSummaryService medicalHistoryService;

    @PostMapping
    public ResponseEntity<ObstetricSummaryDetails> createPatient(HttpServletRequest request, @RequestBody ObstetricSumaryReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        ObstetricSummaryDetails created = medicalHistoryService.createObstetricSummary(actor, req);
        return ResponseEntity.ok(created);
    }

    @PostMapping("/{patientId}/query")
    public ResponseEntity<Optional<ObsSummaryEntity>> query(HttpServletRequest request,
                                                            @Parameter(name = "patientId", description = "Patient ID", required = true)
                                                                @PathVariable("patientId") Long patientId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        Optional<ObsSummaryEntity> res = medicalHistoryService.queryObstetricSummary(actor,patientId);
        return ResponseEntity.ok(res);
    }
}
