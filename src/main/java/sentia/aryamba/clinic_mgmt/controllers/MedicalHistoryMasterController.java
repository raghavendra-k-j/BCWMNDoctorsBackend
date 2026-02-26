package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterUpsertRequest;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.services.MedicalHistoryMasterDataService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.services.MedicalHistoryMasterUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/patient/medicalhistorymaster")
@RequiredArgsConstructor
public class MedicalHistoryMasterController {


    private final CurrentActorService currentActorService;
    private final MedicalHistoryMasterDataService medicalHistoryMasterDataServie;
    private final MedicalHistoryMasterUpsertService medicalHistoryMasterUpsertService;


    @Operation(summary = "get medical history master data")
    @GetMapping("/{category}")
    public ResponseEntity<List<MedicalHistoryMasterDetails>> getMedicalHistoryMasterData(HttpServletRequest request, @PathVariable String category) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        List<MedicalHistoryMasterDetails> doctorNonWorkingDaysDetails = medicalHistoryMasterDataServie.getMedicalHistoryMasterByCategory(actor, category);
        return ResponseEntity.ok(doctorNonWorkingDaysDetails);
    }

    @PostMapping
    @Operation(summary = "Create Medical history master", description = "Create a new medical history master")
    public ResponseEntity<MedicalHistoryMasterDetails> createMedicalHistoryMaster(HttpServletRequest request, @Valid @RequestBody MedicalHistoryMasterUpsertRequest req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        MedicalHistoryMasterDetails medicaHistoryMasterDetails = medicalHistoryMasterUpsertService.upsertMedicalHistoryMaster(actor, req);
        return ResponseEntity.ok(medicaHistoryMasterDetails);
    }

    // Update an existing availability
    @PostMapping("/{medicalHistoryMasterId}/update")
    @Operation(summary = "Edit Medical history master", description = "Edit a new medical history master")
    public ResponseEntity<MedicalHistoryMasterDetails> update(HttpServletRequest request, @PathVariable("medicalHistoryMasterId") int  medicalHistoryMasterId, @RequestBody MedicalHistoryMasterUpsertRequest req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        req.setMedicalHistoryMasterId(medicalHistoryMasterId);
        MedicalHistoryMasterDetails res = medicalHistoryMasterUpsertService.upsertMedicalHistoryMaster(staff, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "get display order based on category")
    @GetMapping("max-display-order/{category}")
    public ResponseEntity<Integer> getDisplayOrder(HttpServletRequest request, @PathVariable String category) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
       Integer displayOrder  = medicalHistoryMasterDataServie.getDisplayOrderBasedOnCategory(actor, category);
        return ResponseEntity.ok(displayOrder);
    }

}
