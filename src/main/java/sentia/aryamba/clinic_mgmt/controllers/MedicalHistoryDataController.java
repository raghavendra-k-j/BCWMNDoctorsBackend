package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonWorkingDaysUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.doctor_nonworking_days.models.DoctorNonworkingDaysDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataCreateReq;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.models.MedicalHistoryDataDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorydata.services.MedicalHistoryDataUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/patient/medicalhistorydata")
@RequiredArgsConstructor
public class MedicalHistoryDataController {

    private final CurrentActorService currentActorService;
    private final MedicalHistoryDataUpsertService medicalHistoryDataUpsertService;



    @PostMapping
    @Operation(summary = "Create medical history data", description = "Create new medical history data")
    public ResponseEntity<List<MedicalHistoryDataDetails>> createMedicalHistoryData(HttpServletRequest request, @Valid @RequestBody List<MedicalHistoryDataCreateReq> req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<MedicalHistoryDataDetails> medicalHistoryDataDetails = medicalHistoryDataUpsertService.upsertPatientUploadedReport(actor, req);
        return ResponseEntity.ok(medicalHistoryDataDetails);
    }
}
