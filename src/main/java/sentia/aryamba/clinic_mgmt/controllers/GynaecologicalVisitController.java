package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.DiagnosisEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services.GynaeVisitHistoryDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services.GynaeVisitHistoryService;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.services.GynaecologyVisitUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.entity.VisitHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryDetailHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.time.LocalDate;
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


    /*@Operation(summary = "get Visit history by patientId and search & filters")
    @PostMapping("/visithistory/{patientId}")
    public ResponseEntity<PageResponse<GynaeVisitListItemDTO>>
    getVisitHistoryId(
            HttpServletRequest httpRequest,
            @PathVariable String patientId,
            @RequestBody GynaeVisitSearchRequest request
    ) {

        CurrentActor actor = currentActorService.requireActorFromRequest(httpRequest);

        Page<VisitHeaderEntity> page =
                gynaeVisitHistoryService.searchReports(patientId, request);

        PageResponse<GynaeVisitListItemDTO> response =
                new PageResponse<>(
                        page.getContent()
                                .stream()
                                .map(GynaeVisitListItemDTO::toDTO)
                                .toList(),
                        page.getNumber(),
                        page.getSize(),
                        page.getTotalElements(),
                        page.getTotalPages(),
                        page.isLast()
                );

        return ResponseEntity.ok(response);
    }*/


    @Operation(summary = "get visit details by patientId and visit id")
    @GetMapping("/{patientId}/{visitId}")
    public ResponseEntity<CompleteGynaecologyVisitDetails> getVisitDetail(HttpServletRequest request, @PathVariable String patientId, @PathVariable Integer visitId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
//        VisitHistoryDetails currentPregnancyDetails = visitHistoryService.getVisitHistoryById(actor,patientId,visitId);
        CompleteGynaecologyVisitDetails completeVisitDetailsDTO =  gynaeVisitHistoryService.getCompleteVisit(patientId,visitId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }

    @Operation(summary = "get previous visit's diagnosis details by patientId")
    @GetMapping("/{patientId}/{visitId}/previousdiagnosis")
    public ResponseEntity<List<DiagnosisDetails>> getPreviousVisitDiagnosisDetails(HttpServletRequest request, @PathVariable String patientId, @PathVariable Integer visitId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
//        VisitHistoryDetails currentPregnancyDetails = visitHistoryService.getVisitHistoryById(actor,patientId,visitId);
        List<DiagnosisDetails> completeVisitDetailsDTO =  gynaeVisitHistoryService.getPreviousVisitDiagnosisDetails(patientId,visitId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }

    @Operation(summary = "get previous visit's diagnosis details by patientId")
    @GetMapping("/{patientId}/activediagnosis")
    public ResponseEntity<List<DiagnosisDetails>> getActiveDiagnosisDetails(HttpServletRequest request, @PathVariable String patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
//        VisitHistoryDetails currentPregnancyDetails = visitHistoryService.getVisitHistoryById(actor,patientId,visitId);
        List<DiagnosisDetails> completeVisitDetailsDTO =  gynaeVisitHistoryService.getActiveDiagnosisDetails(patientId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }


    @GetMapping("/{patientId}/{visitId}/diagnosis-flow")
    public ResponseEntity<List<DiagnosisDetails>> getDiagnosisFlow(
            @PathVariable String patientId,
            @RequestParam(required = false) Integer visitId) {

        return ResponseEntity.ok(
                gynaeVisitHistoryService.getDiagnosisFlow(patientId, visitId)
        );
    }

   /* @GetMapping("/summary")
    public List<VisitSummaryResponse> getVisitSummary(
            @RequestParam String patientId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(required = false) String search
    ) {
        return gynaeVisitHistoryService.getVisitSummary(patientId, fromDate, toDate, search);
    }*/

   /* @PostMapping("/visithistory/{patientId}")
    public List<VisitSummaryResponse> getVisitSummary(
            @PathVariable  String patientId, @RequestBody GynaeVisitSearchRequest request) {
        return gynaeVisitHistoryService.getVisitSummary(patientId, request);
    }*/

   /* @PostMapping("/visithistory/{patientId}")
    public Page<VisitSummaryResponse> getVisitSummary(
            @PathVariable String patientId,
            @RequestBody GynaeVisitSearchRequest request) {

        return gynaeVisitHistoryService.getVisitSummary(patientId, request);
    }*/


    @PostMapping("/history/{patientId}")
    public Page<VisitSummaryResponse> getVisitHistory(
            @PathVariable String patientId,
            @RequestBody GynaeVisitSearchRequest request) {

        return gynaeVisitHistoryService.getVisitHistory(patientId, request);
    }
}
