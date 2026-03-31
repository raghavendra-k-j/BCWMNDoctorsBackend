package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services.GynaeVisitHistoryDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services.GynaeVisitHistoryService;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services.GynaecologyVisitUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/patient/gynaecologicalvisit")
@RequiredArgsConstructor
public class GynaecologicalVisitController {

    private final CurrentActorService currentActorService;
    private final GynaecologyVisitUpsertService gynaecologyVisitUpsertService;
    private final GynaeVisitHistoryDetailHelper gynaeVisitHistoryDetailHelper;
    private final GynaeVisitHistoryService gynaeVisitHistoryService;



    @PostMapping
    @Operation(summary = "Create Gynaecology  Visit ", description = "Create Gynaecology Visit")
    public ResponseEntity<CompleteGynaecologyVisitDetails> createGynecologyVisit(HttpServletRequest request, @Valid @RequestBody GynaecologyVisitUpsertReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        CompleteGynaecologyVisitDetails details = gynaecologyVisitUpsertService.upsertGynaeVisit(actor, req);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get Visit Number", description = "Get current Visit Number of a patient")
    public ResponseEntity<Integer> getCurrentVisitNumber(HttpServletRequest request, @PathVariable String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        Integer visitNo = gynaecologyVisitUpsertService.generateVisitId(actor, patientId);
        return ResponseEntity.ok(visitNo);
    }

    @GetMapping("appointment/{patientId}")
    @Operation(summary = "Get Appointment Details", description = "Get appointment details of a patient")
    public ResponseEntity<AppointmentDetailsForVisit> getPatientAppointentDetails(HttpServletRequest request, @PathVariable String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        AppointmentDetailsForVisit visitNo = gynaeVisitHistoryDetailHelper.getCurrentAppointmentDetails(actor, patientId);
        return ResponseEntity.ok(visitNo);
    }

    // Update an existing role
    @PostMapping("/{patientId}/{visitId}/update")
    public ResponseEntity<CompleteGynaecologyVisitDetails> update(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable Integer visitId, @RequestBody GynaecologyVisitUpsertReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        // set values into each request item
        req.applyPatientAndVisit(patientId,visitId);
        CompleteGynaecologyVisitDetails res = gynaecologyVisitUpsertService.upsertGynaeVisit(staff, req);
        return ResponseEntity.ok(res);
    }


    @Operation(summary = "get visit details by patientId and visit id")
    @GetMapping("/{patientId}/{visitId}")
    public ResponseEntity<CompleteGynaecologyVisitDetails> getVisitDetail(HttpServletRequest request, @PathVariable String patientId, @PathVariable Integer visitId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        CompleteGynaecologyVisitDetails completeVisitDetailsDTO =  gynaeVisitHistoryService.getCompleteVisit(patientId,visitId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }

    /*@Operation(summary = "get previous visit's diagnosis details by patientId")
    @GetMapping("/{patientId}/{visitId}/previousdiagnosis")
    public ResponseEntity<List<DiagnosisDetails>> getPreviousVisitDiagnosisDetails(HttpServletRequest request, @PathVariable String patientId, @PathVariable Integer visitId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<DiagnosisDetails> completeVisitDetailsDTO =  gynaeVisitHistoryService.getPreviousDiagnosisNew(patientId,visitId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }*/

    @Operation(summary = "get previous visit's diagnosis details by patientId")
    @GetMapping("/{patientId}/{visitId}/activediagnosis")
    public ResponseEntity<List<DiagnosisDetails>> getActiveDiagnosisDetails(HttpServletRequest request, @PathVariable String patientId, @PathVariable Integer visitId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<DiagnosisDetails> completeVisitDetailsDTO =  gynaeVisitHistoryService.getActiveDiagnosisDetails(patientId,visitId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }


    @GetMapping("/{patientId}/{visitId}/diagnosis-flow")
    public ResponseEntity<List<DiagnosisFollowUpDetails>> getDiagnosisFlow(HttpServletRequest request,
            @PathVariable String patientId,
            @RequestParam(required = false) Integer visitId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);

        return ResponseEntity.ok(
                gynaeVisitHistoryService.getDiagnosisWithFollowups(actor,patientId, visitId)
        );
    }


    @PostMapping("/history/{patientId}/{visitType}")
    public Page<VisitSummaryResponse> getVisitHistory(HttpServletRequest request,
            @PathVariable String patientId,
            @PathVariable String visitType,
            @RequestBody GynaeVisitSearchRequest req) {

        CurrentActor actor = currentActorService.requireActorFromRequest(request);


        return gynaeVisitHistoryService.getVisitHistory(actor, patientId, req,visitType);
    }

    @GetMapping("/menarche-height/{patientId}/{visitId}")
    public PrePopulateResponse getMenarcheAndHeight(
            @RequestParam String patientId,
            @RequestParam Integer visitId
    ) {
        return gynaeVisitHistoryService.getMenarcheAndHeight(patientId, visitId);
    }


    @GetMapping("/{patientId}/{visitId}/visitsummaryforprint")
    public ResponseEntity<VisitSummaryForPrint> getVisitSummaryForPrint(
            @PathVariable String patientId,
            @PathVariable Integer visitId) {

        return ResponseEntity.ok(
                gynaeVisitHistoryService.getVisitSummaryForPrint(patientId, visitId)
        );
    }


    @GetMapping("/{patientId}/{visitId}/diagnosisfollowupdetais")
    public ResponseEntity<List<DiagnosisFollowUpChildDetails>> getDiagnosisFollowUpDetails(HttpServletRequest request,
                                                                           @PathVariable String patientId,
                                                                           @RequestParam Integer visitId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);

        return ResponseEntity.ok(
                gynaeVisitHistoryService.getActiveDiagnosisFollowUpDetails(actor,patientId, visitId));
    }

    @PostMapping("/{patientId}/{visitDiagnosisId}/delete")
    @Operation(summary = "Delete diagnosis", description = "Delete diagnosis by diagnosisid")
    public ResponseEntity<DiagnosisDetails> deleteDiagnosis(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable("visitDiagnosisId") Long visitDiagnosisId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var diagnosisDetails = gynaecologyVisitUpsertService.deleteDiagnosis(actor, patientId, visitDiagnosisId);
        return ResponseEntity.ok(diagnosisDetails);
    }

    @PostMapping("/{patientId}/{presscriptionId}/deletePrescription")
    @Operation(summary = "Delete Prescription", description = "Delete Prescription by Prescription Id")
    public ResponseEntity<PrescriptionDetailsDTO> deletePrescription(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable("presscriptionId") Integer presscriptionId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var details = gynaecologyVisitUpsertService.deletePrescription(actor, patientId, presscriptionId);
        return ResponseEntity.ok(details);
    }
}
