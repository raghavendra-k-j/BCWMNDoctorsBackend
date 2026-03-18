package sentia.aryamba.clinic_mgmt.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientoverview.models.PatientOverViewDTO;
import sentia.aryamba.clinic_mgmt.modules.patientoverview.service.PatientOverViewService;
import sentia.aryamba.clinic_mgmt.modules.patientstatus.service.PatientRiskService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/patient/overview")
@RequiredArgsConstructor
public class PatientOverviewController {

    private final CurrentActorService currentActorService;
    private final PatientOverViewService patientOverViewService;

    @Operation(summary = "get patient overview by patientId")
    @GetMapping("/{patientId}")
    public ResponseEntity<PatientOverViewDTO> getObstetricSummaryDetail(HttpServletRequest request, @PathVariable String patientId) throws JsonProcessingException {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        PatientOverViewDTO obsSummaryDetails = patientOverViewService.getRiskSummary(actor,patientId);
        return ResponseEntity.ok(obsSummaryDetails);
    }
}
