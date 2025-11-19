package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricHistoryService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.List;

@RestController
@RequestMapping("/patients/obstetrichistory")
@RequiredArgsConstructor
public class ObstetricHistoryController {

    private final CurrentStaffService currentStaffService;
    private final ObstetricHistoryService obstetricHistoryService;

    @Operation(summary = "Create a new obstetric history")
    @PostMapping
    public ResponseEntity<ObstetricHistoryDetails> createObstetricHistory(HttpServletRequest request, @RequestBody ObstetricHistoryReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        ObstetricHistoryDetails created = obstetricHistoryService.createObstetricHistory(actor, req);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "get obstetric history by patientId")
    @GetMapping("/{patientId}")
    public ResponseEntity<List<ObstetricHistoryDetails>> getObstetricHistoryDetail(HttpServletRequest request, @PathVariable Long patientId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<ObstetricHistoryDetails> obstetricHistoryDetails = obstetricHistoryService.getObstetricHistoryById(actor, patientId);
        return ResponseEntity.ok(obstetricHistoryDetails);
    }
}
