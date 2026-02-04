package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.CompleteMedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.DrugAllergiesResponse;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services.MedicalHistoryDataService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services.MedicalHistoryDataUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricSummaryResponse;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/patient/medicalhistorydata")
@RequiredArgsConstructor
public class MedicalHistoryDataController {

    private final CurrentActorService currentActorService;
    private final MedicalHistoryDataUpsertService medicalHistoryDataUpsertService;
    private final MedicalHistoryDataService doctorAvailService;
    private final MedicalHistoryDataService medicalHistoryDataService;

    @PostMapping
    @Operation(summary = "Create medical history data", description = "Create new medical history data")
    public ResponseEntity <CompleteMedicalHistoryDataDetails> createMedicalHistoryData(HttpServletRequest request, @Valid @RequestBody List<MedicalHistoryDataCreateReq> req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        CompleteMedicalHistoryDataDetails medicalHistoryDataDetails = medicalHistoryDataUpsertService.upsertMedicalHistoryData(actor, req);
        return ResponseEntity.ok(medicalHistoryDataDetails);
    }

    @Operation(summary = "get medical history data by patient id , visit id and visit type")
    @GetMapping("/{patientId}/{visitId}/{visitType}")
    public ResponseEntity<CompleteMedicalHistoryDataDetails> getMedicalHistoryData(HttpServletRequest request, @PathVariable String patientId,@PathVariable Integer visitId,@PathVariable String  visitType) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        CompleteMedicalHistoryDataDetails pregnancyDetails = doctorAvailService.getMedicalHistoryDataByVisitId(actor, patientId, visitId,visitType);
        return ResponseEntity.ok(pregnancyDetails);
    }

    // Update an existing medical history data
    @PostMapping("/{patientId}/{visitId}/{visitType}")
    public ResponseEntity<CompleteMedicalHistoryDataDetails> update(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable("visitId") Integer visitId,@PathVariable("visitType") String visitType, @RequestBody List<MedicalHistoryDataCreateReq> req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        // set values into each request item
        req.forEach(r -> {
            r.setPatientId(patientId);
            r.setVisitId(visitId);
            r.setVisitType(visitType);
        });
        CompleteMedicalHistoryDataDetails res = medicalHistoryDataUpsertService.upsertMedicalHistoryData(staff, req);
        return ResponseEntity.ok(res);
    }


    @GetMapping("/{patientId}/drug-allergies")
    public ResponseEntity<List<DrugAllergiesResponse>> getDrugAllergies(
            @PathVariable String patientId) {

        return ResponseEntity.ok(
                medicalHistoryDataService.getDrugAllergiesByPatientId(patientId)
        );
    }

}
