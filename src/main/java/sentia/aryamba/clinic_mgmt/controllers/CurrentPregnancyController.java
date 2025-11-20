package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.MedicalHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.CurrentPregnancyService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.CurrentPregnancyUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.MedicalHistoryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.List;

@RestController
@RequestMapping("/patients/currentpregnancy")
@RequiredArgsConstructor
public class CurrentPregnancyController {


    private final CurrentStaffService currentStaffService;
    private final CurrentPregnancyService currentPregnancyService;
    private final CurrentPregnancyUpsertService currentPregUpsertService;


    @Operation(summary = "Create a new pregnancy")
    @PostMapping
    public ResponseEntity<CurrentPregnancyDetails> createCurrentPregnancy(HttpServletRequest request, @RequestBody CurrentPregnancyReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        CurrentPregnancyDetails created = currentPregnancyService.createCurrentPregnancy(actor, req);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "get pregnancy details by patientId and pregnantId")
    @GetMapping("/{patientId}/{patientPregId}")
    public ResponseEntity<CurrentPregnancyDetails> getCurrentPregnancyDetail(HttpServletRequest request, @PathVariable Long patientId, @PathVariable Integer patientPregId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        CurrentPregnancyDetails currentPregnancyDetails = currentPregnancyService.getCurrentPregnancyById(actor,patientId,patientPregId);
        return ResponseEntity.ok(currentPregnancyDetails);
    }

    @Operation(summary = "get pregnancy by patientId")
    @GetMapping("/{patientId}")
    public ResponseEntity<List<CurrentPregnancyDetails>> getPregnancyDetail(HttpServletRequest request, @PathVariable Long patientId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<CurrentPregnancyDetails> pregnancyDetails = currentPregnancyService.getPregnancyById(actor, patientId);
        return ResponseEntity.ok(pregnancyDetails);
    }


    // Update an existing role
    @PostMapping("/{patientId}/{patientPregId}/update")
    public ResponseEntity<CurrentPregnancyDetails> update(HttpServletRequest request, @PathVariable("patientId") Long patientId, @PathVariable Integer patientPregId, @RequestBody CurrentPregnancyReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setPatientId(patientId);
        req.setPatientPregId(patientPregId);
        CurrentPregnancyDetails res = currentPregUpsertService.updateCurrentPregnancy(staff, req);
        return ResponseEntity.ok(res);
    }
}
