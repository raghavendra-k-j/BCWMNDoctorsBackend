package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.CompleteGynaecologyVisitDetails;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.GynaecologyVisitUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services.GynaeVisitHistoryDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services.GynaecologyVisitUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.AppointmentDetailsForVisit;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/patient/gynaecologicalvisit")
@RequiredArgsConstructor
public class GynaecologicalVisitController {

    private final CurrentActorService currentActorService;
    private final GynaecologyVisitUpsertService gynaecologyVisitUpsertService;
    private final GynaeVisitHistoryDetailHelper gynaeVisitHistoryDetailHelper;



    @PostMapping
    @Operation(summary = "Create Gynaecology  Visit ", description = "Create Gynaecology Visit")
    public ResponseEntity<CompleteGynaecologyVisitDetails> createGynecologyVisit(HttpServletRequest request, @Valid @RequestBody GynaecologyVisitUpsertReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        CompleteGynaecologyVisitDetails details = gynaecologyVisitUpsertService.upsertGynaeVisit(actor, req);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get Visit Number", description = "Get current Visit Number of a patient")
    public ResponseEntity<Integer> getCurrentVisitNumber(HttpServletRequest request, @PathVariable Long patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        Integer visitNo = gynaecologyVisitUpsertService.generateVisitId(actor, patientId);
        return ResponseEntity.ok(visitNo);
    }

    @GetMapping("appointment/{patientId}")
    @Operation(summary = "Get Appointment Details", description = "Get appointment details of a patient")
    public ResponseEntity<AppointmentDetailsForVisit> getPatientAppointentDetails(HttpServletRequest request, @PathVariable Long patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        AppointmentDetailsForVisit visitNo = gynaeVisitHistoryDetailHelper.getCurrentAppointmentDetails(actor, patientId);
        return ResponseEntity.ok(visitNo);
    }


}
