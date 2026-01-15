package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityDetails;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.AvailabilityService;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services.MedicalHistoryDataService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services.MedicalHistoryDataUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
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





    @PostMapping
    @Operation(summary = "Create medical history data", description = "Create new medical history data")
    public ResponseEntity<List<MedicalHistoryDataDetails>> createMedicalHistoryData(HttpServletRequest request, @Valid @RequestBody List<MedicalHistoryDataCreateReq> req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<MedicalHistoryDataDetails> medicalHistoryDataDetails = medicalHistoryDataUpsertService.upsertPatientUploadedReport(actor, req);
        return ResponseEntity.ok(medicalHistoryDataDetails);
    }

    @Operation(summary = "get medical history data by patient id , visit id and visit type")
    @GetMapping("/{patientId}/{visitId}/{visitType}")
    public ResponseEntity<List<MedicalHistoryDataDetails>> getMedicalHistoryData(HttpServletRequest request, @PathVariable Long patientId,@PathVariable Integer visitId,@PathVariable String  visitType) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<MedicalHistoryDataDetails> pregnancyDetails = doctorAvailService.getMedicalHistoryDataByVisitId(actor, patientId, visitId,visitType);
        return ResponseEntity.ok(pregnancyDetails);
    }



}
