package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.MedicalHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.MedicalHistoryService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.Optional;

@RestController
@RequestMapping("/patients/medicalhistory")
@RequiredArgsConstructor
public class PatientMedicalHistoryController {

    private final CurrentStaffService currentStaffService;
    private final MedicalHistoryService medicalHistoryService;

//    @PostMapping
//    public ResponseEntity<MedicalHistoryDetails> createPatient(HttpServletRequest request, @RequestBody MedicalHistoryReq req) {
//        CurrentStaff actor = currentStaffService.requireFromRequest(request);
//        MedicalHistoryDetails created = medicalHistoryService.createMedicalHistory(actor, req);
//        return ResponseEntity.ok(created);
//    }

//    @PostMapping("/{patientId}/query")
//    public ResponseEntity<Optional<MedicalHistoryEntity>> query(HttpServletRequest request,
//                                                                @Parameter(name = "patientId", description = "Patient ID", required = true)
//                                                                @PathVariable("patientId") Long patientId) {
//        CurrentStaff actor = currentStaffService.requireFromRequest(request);
////        Optional<MedicalHistoryEntity> res = medicalHistoryService.getMedicalHistoryById(actor,patientId);
////        return ResponseEntity.ok(res);
//        return ResponseEntity.ok(null);
//    }
}
