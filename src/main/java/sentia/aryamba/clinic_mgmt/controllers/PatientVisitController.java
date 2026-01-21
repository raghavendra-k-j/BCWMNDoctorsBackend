package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDTO;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryService;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/api/visit-history")
@RequiredArgsConstructor
public class PatientVisitController {

    private final CurrentActorService currentActorService;
    private final VisitHistoryUpsertService visitHistoryUpsertService;
    private final VisitHistoryDetailHelper visitHistoryDetailHelper;
    private final VisitHistoryService visitHistoryService;

    @PostMapping
    @Operation(summary = "Create Visit History", description = "Create Visit History + Prescriptions + Investigations")
    public ResponseEntity<CompleteVisitDetailsDTO> createVisitHistory(HttpServletRequest request, @Valid @RequestBody VisitHistoryUpsertReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        CompleteVisitDetailsDTO details = visitHistoryUpsertService.upsertVisitHistory(actor, req);
        return ResponseEntity.ok(details);
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get Visit Number", description = "Get current Visit Number of a patient")
    public ResponseEntity<Integer> getCurrentVisitNumber(HttpServletRequest request, @PathVariable String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        Integer visitNo = visitHistoryUpsertService.generateVisitId(actor, patientId);
        return ResponseEntity.ok(visitNo);
    }

    @GetMapping("appointment/{patientId}")
    @Operation(summary = "Get Appointment Details", description = "Get appointment details of a patient")
    public ResponseEntity<AppointmentDetailsForVisit> getPatientAppointentDetails(HttpServletRequest request, @PathVariable String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        AppointmentDetailsForVisit visitNo = visitHistoryDetailHelper.getCurrentAppointmentDetails(actor, patientId);
        return ResponseEntity.ok(visitNo);
    }


    @Operation(summary = "get visit details by patientId and visit id")
    @GetMapping("/{patientId}/{visitId}")
    public ResponseEntity<CompleteVisitDetailsDTO> getVisitDetail(HttpServletRequest request, @PathVariable String patientId, @PathVariable Integer visitId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
//        VisitHistoryDetails currentPregnancyDetails = visitHistoryService.getVisitHistoryById(actor,patientId,visitId);
       CompleteVisitDetailsDTO completeVisitDetailsDTO =  visitHistoryService.getCompleteVisit(patientId,visitId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }

    /*@Operation(summary = "get Visit history by patientId")
    @GetMapping("/visithistory/{patientId}")
    public ResponseEntity<List<VisitListItemDTO>> getVisitHistoryId(HttpServletRequest request, @PathVariable Long patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        List<VisitListItemDTO> visitList = visitHistoryService.getVisitHistorybyPatient(patientId);
        return ResponseEntity.ok(visitList);
    }*/

    @Operation(summary = "get Visit history by patientId and search & filters")
    @PostMapping("/visithistory/{patientId}")
    public ResponseEntity<PageResponse<VisitListItemDTO>>
    getVisitHistoryId(
            HttpServletRequest httpRequest,
            @PathVariable String patientId,
            @RequestBody VisitSearchRequest request
    ) {

        CurrentActor actor = currentActorService.requireActorFromRequest(httpRequest);

        Page<VisitHistoryEntity> page =
                visitHistoryService.searchReports(patientId, request);

        PageResponse<VisitListItemDTO> response =
                new PageResponse<>(
                        page.getContent()
                                .stream()
                                .map(VisitListItemDTO::toDTO)
                                .toList(),
                        page.getNumber(),
                        page.getSize(),
                        page.getTotalElements(),
                        page.getTotalPages(),
                        page.isLast()
                );

        return ResponseEntity.ok(response);
    }


    // Update an existing role
    @PostMapping("/{patientId}/{visitId}/update")
    public ResponseEntity<CompleteVisitDetailsDTO> update(HttpServletRequest request, @PathVariable("patientId") String patientId, @PathVariable Integer visitId, @RequestBody VisitHistoryUpsertReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        req.setPatientId(patientId);
        req.setVisitId(visitId);
        CompleteVisitDetailsDTO res = visitHistoryUpsertService.upsertVisitHistory(staff, req);
        return ResponseEntity.ok(res);
    }
}
