package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.MedicalHistoryService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.MedicalHistoryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/patients/medicalhistory")
@RequiredArgsConstructor
public class MedicalHistoryController {

    private final CurrentActorService currentActorService;
    private final MedicalHistoryService medicalHistoryService;
    private final MedicalHistoryUpsertService medicalHistoryUpsertService;


    @Operation(summary = "Create a new medical history")
    @PostMapping
    public ResponseEntity<MedicalHistoryDetails> createMedicalHistory(HttpServletRequest request, @RequestBody MedicalHistoryReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        MedicalHistoryDetails created = medicalHistoryService.createMedicalHistory(actor, req);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "get medical history by patientId")
    @GetMapping("/{patientId}")
    public ResponseEntity<MedicalHistoryDetails> getMedicalHistoryDetail(HttpServletRequest request, @PathVariable String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        MedicalHistoryDetails medicalHistoryDetails = medicalHistoryService.getMedicalHistoryById(actor, patientId);
        return ResponseEntity.ok(medicalHistoryDetails);
    }

    // Update an existing role
    @PostMapping("/{patientId}/update")
    public ResponseEntity<MedicalHistoryDetails> update(HttpServletRequest request, @PathVariable("patientId") String patientId, @RequestBody MedicalHistoryReq req) {
        CurrentStaff staff = currentActorService.requireFromRequest(request);
        req.setPatientId(patientId);
        MedicalHistoryDetails res = medicalHistoryUpsertService.updateMedicalHistory(staff, req);
        return ResponseEntity.ok(res);
    }

   /* @Operation(summary = "get medical history by allergies")
    @GetMapping("/medicalhistory/{allergies}")
    public ResponseEntity<MedicalHistoryDetails> getAllergies(HttpServletRequest request, @PathVariable String allergies) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        MedicalHistoryDetails medicalHistoryDetails = medicalHistoryService.getAllergies(actor, allergies);
        return ResponseEntity.ok(medicalHistoryDetails);
    }*/
}
