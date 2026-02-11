package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.DrugAllergiesResponse;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryOverviewResponse;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services.CurrentMedicationUpsertService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services.MedicalHistoryDataService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services.MedicalHistoryDataUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/patient/medicalhistorydata")
@RequiredArgsConstructor
public class MedicalHistoryDataController {

    private final CurrentActorService currentActorService;
    private final MedicalHistoryDataUpsertService medicalHistoryDataUpsertService;
    private final MedicalHistoryDataService medicalHistoryDataService;
    private final CurrentMedicationUpsertService currentMedicationUpsertService;

    @PostMapping
    @Operation(summary = "Create medical history data", description = "Create new medical history data")
    public ResponseEntity <List<MedicalHistoryDataDetails>> createMedicalHistoryData(HttpServletRequest request, @Valid @RequestBody List<MedicalHistoryDataCreateReq> req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<MedicalHistoryDataDetails> medicalHistoryDataDetails = medicalHistoryDataUpsertService.upsertMedicalHistoryData(actor, req);
        return ResponseEntity.ok(medicalHistoryDataDetails);
    }

    @Operation(summary = "get medical history data by patient id , visit id , visit type and category")
    @GetMapping("/{patientId}/{visitId}/{visitType}/{category}")
    public ResponseEntity<List<MedicalHistoryDataDetails>> getMedicalHistoryData(HttpServletRequest request, @PathVariable String patientId,@PathVariable Integer visitId,@PathVariable String  visitType,@PathVariable String category) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<MedicalHistoryDataDetails> medicalHistoryDetails = medicalHistoryDataService.getMedicalHistoryDataByVisitId(actor, patientId, visitId,visitType,category);
        return ResponseEntity.ok(medicalHistoryDetails);
    }


    // Update an existing medical history data
    @PostMapping("/{patientId}/{visitId}/{visitType}/{category}")
    @Operation(summary = "Update Medical history", description = "Update Medical history")
    public ResponseEntity<List<MedicalHistoryDataDetails>> update(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable("visitId") Integer visitId,@PathVariable("visitType") String visitType, @RequestBody List<MedicalHistoryDataCreateReq> req,@PathVariable String category) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        // set values into each request item
        req.forEach(r -> {
            r.setPatientId(patientId);
            r.setVisitId(visitId);
            r.setVisitType(visitType);
        });
        List<MedicalHistoryDataDetails> res = medicalHistoryDataUpsertService.upsertMedicalHistoryData(staff, req);
        return ResponseEntity.ok(res);
    }


    @GetMapping("/{patientId}/drug-allergies")
    public ResponseEntity<List<DrugAllergiesResponse>> getDrugAllergies(
            @PathVariable String patientId) {

        return ResponseEntity.ok(
                medicalHistoryDataService.getDrugAllergiesByPatientId(patientId)
        );
    }

    @Operation(summary = "get current medication by patient id , visit id and visit type")
    @GetMapping("/{patientId}/{visitId}/{visitType}")
    public ResponseEntity<List<PrescriptionDetailsDTO>> getCurrentMedications(HttpServletRequest request, @PathVariable String patientId, @PathVariable Integer visitId, @PathVariable String  visitType) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<PrescriptionDetailsDTO> pregnancyDetails = medicalHistoryDataService.getCurrentMedications(actor, patientId, visitId,visitType);
        return ResponseEntity.ok(pregnancyDetails);
    }

    @PostMapping("/currentmedication")
    @Operation(summary = "Create current medication", description = "Create new current medication")
    public ResponseEntity <List<PrescriptionDetailsDTO>> createCurrentMedication(HttpServletRequest request, @Valid @RequestBody List<PrescriptionReq> req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<PrescriptionDetailsDTO> medicalHistoryDataDetails = currentMedicationUpsertService.upsertCurrentMedication(actor, req);
        return ResponseEntity.ok(medicalHistoryDataDetails);
    }

    // Update an existing medical history data
    @PostMapping("/{patientId}/{visitId}/{visitType}")
    @Operation(summary = "Update current medication", description = "Update current medication")
    public ResponseEntity<List<PrescriptionDetailsDTO>> updateCurrentMedications(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable("visitId") Integer visitId,@PathVariable("visitType") String visitType, @RequestBody List<PrescriptionReq> req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);

        // set values into each request item
        req.forEach(r -> {
            r.setPatientId(patientId);
            r.setVisitId(visitId);
            r.setVisitType(visitType);
        });
        List<PrescriptionDetailsDTO> res = currentMedicationUpsertService.upsertCurrentMedication(staff, req);
        return ResponseEntity.ok(res);
    }

    @GetMapping("overview/{patientId}/{visitType}")
    public ResponseEntity<MedicalHistoryOverviewResponse> getMedicalHistoryOverView(HttpServletRequest request, @PathVariable("patientId") String patientId,@PathVariable("visitType") String visitType)
    {
        CurrentStaff actor = currentActorService.requireFromRequest(request);

        MedicalHistoryOverviewResponse medicalHistoryOverviewResponse = medicalHistoryDataService.getOverview(actor,patientId,visitType);
        return ResponseEntity.ok(medicalHistoryOverviewResponse);
    }
}
