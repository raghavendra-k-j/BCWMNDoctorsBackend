package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.ObstetricHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricHistoryService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.ObstetricHistoryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/patients/obstetrichistory")
@RequiredArgsConstructor
public class ObstetricHistoryController {

    private final CurrentActorService currentActorService;
    private final ObstetricHistoryService obstetricHistoryService;
    private final ObstetricHistoryUpsertService obstetricHistoryUpsertService;

    @Operation(summary = "Create a new obstetric history")
    @PostMapping
    public ResponseEntity<ObstetricHistoryDetails> createObstetricHistory(HttpServletRequest request, @RequestBody ObstetricHistoryReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        ObstetricHistoryDetails created = obstetricHistoryService.createObstetricHistory(actor, req);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "get obstetric history by patientId")
    @GetMapping("/{patientId}")
    public ResponseEntity<List<ObstetricHistoryDetails>> getObstetricHistoryDetail(HttpServletRequest request, @PathVariable String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<ObstetricHistoryDetails> obstetricHistoryDetails = obstetricHistoryService.getObstetricHistoryById(actor, patientId);
        return ResponseEntity.ok(obstetricHistoryDetails);
    }

    // Update an existing role
    @PostMapping("/{patientId}/{pregnancyNo}/update")
    public ResponseEntity<ObstetricHistoryDetails> update(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable("pregnancyNo") Integer pregnancyNo, @RequestBody ObstetricHistoryReq req) {
        CurrentStaff staff = currentActorService.requireFromRequest(request);
        req.setPatientId(patientId);
        req.setPregnancyNo(pregnancyNo);
        ObstetricHistoryDetails res = obstetricHistoryUpsertService.updateObstetricHistory(staff, req);
        return ResponseEntity.ok(res);
    }
}
