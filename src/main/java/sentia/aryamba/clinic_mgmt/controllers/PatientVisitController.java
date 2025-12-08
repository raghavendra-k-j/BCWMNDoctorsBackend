package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.CurrentPregnancyReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryService;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.List;

@RestController
@RequestMapping("/api/visit-history")
@RequiredArgsConstructor
public class PatientVisitController {

    private final CurrentStaffService currentStaffService;
    private final VisitHistoryUpsertService visitHistoryUpsertService;
    private final VisitHistoryDetailHelper visitHistoryDetailHelper;
    private final VisitHistoryService visitHistoryService;

    @PostMapping
    @Operation(summary = "Create Visit History", description = "Create Visit History + Prescriptions + Investigations")
    public ResponseEntity<CompleteVisitDetailsDTO> createVisitHistory(HttpServletRequest request, @Valid @RequestBody VisitHistoryUpsertReq req
    ) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        CompleteVisitDetailsDTO details = visitHistoryUpsertService.upsertVisitHistory(actor, req);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get Visit Number", description = "Get current Visit Number of a patient")
    public ResponseEntity<Integer> getCurrentVisitNumber(HttpServletRequest request, @PathVariable Long patientId
    ) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        Integer visitNo = visitHistoryUpsertService.generateVisitId(actor, patientId);
        return ResponseEntity.ok(visitNo);
    }

    @GetMapping("appointment/{patientId}")
    @Operation(summary = "Get Appointment Details", description = "Get appointment details of a patient")
    public ResponseEntity<AppointmentDetailsForVisit> getPatientAppointentDetails(
            HttpServletRequest request, @PathVariable Long patientId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        AppointmentDetailsForVisit visitNo = visitHistoryDetailHelper.getCurrentAppointmentDetails(actor, patientId);
        return ResponseEntity.ok(visitNo);
    }


    @Operation(summary = "get visit details by patientId and visit id")
    @GetMapping("/{patientId}/{visitId}")
    public ResponseEntity<CompleteVisitDetailsDTO> getVisitDetail(HttpServletRequest request, @PathVariable Long patientId, @PathVariable Integer visitId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
//        VisitHistoryDetails currentPregnancyDetails = visitHistoryService.getVisitHistoryById(actor,patientId,visitId);
       CompleteVisitDetailsDTO completeVisitDetailsDTO =  visitHistoryService.getCompleteVisit(patientId,visitId,actor.getFirstName());
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }

    @Operation(summary = "get Visit history by patientId")
    @GetMapping("/visithistory/{patientId}")
    public ResponseEntity<List<VisitListItemDTO>> getVisitHistoryId(HttpServletRequest request, @PathVariable Long patientId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<VisitListItemDTO> visitList = visitHistoryService.getVisitHistorybyPatient(patientId);
        return ResponseEntity.ok(visitList);
    }


    // Update an existing role
    @PostMapping("/{patientId}/{visitId}/update")
    public ResponseEntity<CompleteVisitDetailsDTO> update(HttpServletRequest request, @PathVariable("patientId") Long patientId, @PathVariable Integer visitId, @RequestBody VisitHistoryUpsertReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setPatientId(patientId);
        req.setVisitId(visitId);
        CompleteVisitDetailsDTO res = visitHistoryUpsertService.upsertVisitHistory(staff, req);
        return ResponseEntity.ok(res);
    }
}
