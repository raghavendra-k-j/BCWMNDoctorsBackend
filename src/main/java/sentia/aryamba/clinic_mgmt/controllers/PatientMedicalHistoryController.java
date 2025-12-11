package sentia.aryamba.clinic_mgmt.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.MedicalHistoryService;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/patients/medicalhistory")
@RequiredArgsConstructor
public class PatientMedicalHistoryController {

    private final CurrentActorService currentActorService;
    private final MedicalHistoryService medicalHistoryService;

//    @PostMapping
//    public ResponseEntity<MedicalHistoryDetails> createPatient(HttpServletRequest request, @RequestBody MedicalHistoryReq req) {
//        CurrentStaff actor = currentActorService.requireFromRequest(request);
//        MedicalHistoryDetails created = medicalHistoryService.createMedicalHistory(actor, req);
//        return ResponseEntity.ok(created);
//    }

//    @PostMapping("/{patientId}/query")
//    public ResponseEntity<Optional<MedicalHistoryEntity>> query(HttpServletRequest request,
//                                                                @Parameter(name = "patientId", description = "Patient ID", required = true)
//                                                                @PathVariable("patientId") Long patientId) {
//        CurrentStaff actor = currentActorService.requireFromRequest(request);
////        Optional<MedicalHistoryEntity> res = medicalHistoryService.getMedicalHistoryById(actor,patientId);
////        return ResponseEntity.ok(res);
//        return ResponseEntity.ok(null);
//    }
}
