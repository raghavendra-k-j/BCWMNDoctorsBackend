package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.commons.models.UpdateActivatableReq;
import sentia.aryamba.clinic_mgmt.modules.patient.models.PatientRegDetails;
import sentia.aryamba.clinic_mgmt.modules.patient.models.UpsertPatientRegReq;
import sentia.aryamba.clinic_mgmt.modules.patient.service.PatientUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CreatePatientReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.QueryPatientsReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.CreatePatientService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientActiveStatusService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientDetailsService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.QueryPatientsService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.Map;

@RestController
@RequestMapping("/v2/patients")
@RequiredArgsConstructor
public class PatientMgmtController {

    private final CurrentStaffService currentStaffService;
    private final QueryPatientsService queryPatientsService;
    private final CreatePatientService createPatientService;
    private final PatientDetailsService patientDetailsService;
    private final PatientActiveStatusService patientActiveStatusService;
    private final PatientUpsertService patientUpsertService;

    @PostMapping("/query")
    public ResponseEntity<PagedRes<PatientListItem>> query(HttpServletRequest request, @RequestBody QueryPatientsReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PagedRes<PatientListItem> res = queryPatientsService.queryPatients(actor, req);
        return ResponseEntity.ok(res);
    }

    @PostMapping
    public ResponseEntity<PatientDetails> createPatient(HttpServletRequest request, @RequestBody CreatePatientReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PatientDetails created = createPatientService.createPatient(actor, req);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{patientId}")
    public ResponseEntity<PatientDetails> getPatientDetail(HttpServletRequest request, @PathVariable Long patientId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PatientDetails patientDetail = patientDetailsService.getPatientDetailsById(actor, patientId);
        return ResponseEntity.ok(patientDetail);
    }

    // Update an existing role
    @PostMapping("/{patientId}/update")
    public ResponseEntity<PatientDetails> update(HttpServletRequest request, @PathVariable("patientId") Long patientId, @RequestBody UpsertPatientRegReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setPatientId(patientId);
        PatientDetails res = patientUpsertService.updatePatient(staff, req);
        return ResponseEntity.ok(res);
    }

    // Update an existing role
    @PostMapping("/{patientId}/updateStatus")
    public ResponseEntity<PatientDetails> updateStatus(HttpServletRequest request, @PathVariable("patientId") Long patientId, @RequestBody UpdateActivatableReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setId(patientId);
        PatientDetails res = patientUpsertService.updateActiveStatus(staff, req);
        return ResponseEntity.ok(res);
    }


    @PostMapping("/{patientId}/deactivate")
    public PatientDetails deactivatePatient(
            HttpServletRequest request,
            @PathVariable("patientId") Long patientId,
            @RequestBody Map<String, String> body
    ) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        String reason = body.get("reason");
        return patientActiveStatusService.deactivatePatient(actor, patientId, reason);
    }


}