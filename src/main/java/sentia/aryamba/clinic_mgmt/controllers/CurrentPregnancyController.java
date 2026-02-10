package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.CurrentPregnancyService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.CurrentPregnancyUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/patients/currentpregnancy")
@RequiredArgsConstructor
public class CurrentPregnancyController {


    private final CurrentActorService currentActorService;
    private final CurrentPregnancyService currentPregnancyService;
    private final CurrentPregnancyUpsertService currentPregUpsertService;


    @Operation(summary = "Create a new pregnancy")
    @PostMapping
    public ResponseEntity<CurrentPregnancyDetails> createCurrentPregnancy(HttpServletRequest request, @RequestBody CurrentPregnancyReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        CurrentPregnancyDetails created = currentPregnancyService.createCurrentPregnancy(actor, req);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "get pregnancy details by patientId and pregnantId")
    @GetMapping("/{patientId}/{patientPregId}")
    public ResponseEntity<CurrentPregnancyDetails> getCurrentPregnancyDetail(HttpServletRequest request, @PathVariable String patientId, @PathVariable Integer patientPregId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        CurrentPregnancyDetails currentPregnancyDetails = currentPregnancyService.getCurrentPregnancyById(actor,patientId,patientPregId);
        return ResponseEntity.ok(currentPregnancyDetails);
    }

    @Operation(summary = "get pregnancy by patientId")
    @GetMapping("/{patientId}")
    public ResponseEntity<List<CurrentPregnancyDetails>> getPregnancyDetail(HttpServletRequest request, @PathVariable String patientId) {
//        CurrentStaff actor = currentActorService.requireFromRequest(request);
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<CurrentPregnancyDetails> pregnancyDetails = currentPregnancyService.getPregnancyById(actor, patientId);
        return ResponseEntity.ok(pregnancyDetails);
    }


    // Update an existing role
    @PostMapping("/{patientId}/{patientPregId}/update")
    public ResponseEntity<CurrentPregnancyDetails> update(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable Integer patientPregId, @RequestBody CurrentPregnancyReq req) {
        CurrentStaff staff = currentActorService.requireFromRequest(request);
        req.setPatientId(patientId);
        req.setPatientPregId(patientPregId);
        CurrentPregnancyDetails res = currentPregUpsertService.updateCurrentPregnancy(staff, req);
        return ResponseEntity.ok(res);
    }
}
