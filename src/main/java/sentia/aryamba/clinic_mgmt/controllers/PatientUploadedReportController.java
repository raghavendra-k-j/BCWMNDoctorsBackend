package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelResponseDto;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.*;
import sentia.aryamba.clinic_mgmt.modules.patientreports.repository.PatientUploadedReportRepository;
import sentia.aryamba.clinic_mgmt.modules.patientreports.services.PatientUploadedReportService;
import sentia.aryamba.clinic_mgmt.modules.patientreports.services.PatientUploadedReportUpsertServices;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentPatient;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/patient/patientuploadedreport")
@RequiredArgsConstructor
public class PatientUploadedReportController {

    private final CurrentActorService currentActorService;
    private final PatientUploadedReportService patientUploadedReportService;
    private final PatientUploadedReportUpsertServices patientUploadedReportUpsertServices;
    private final PatientUploadedReportRepository patientUploadedReportRepository;


   /* @PostMapping
    @Operation(summary = "Create Patient Uploaded Report", description = "Create a Patient Uploaded Report")
    public ResponseEntity<PatientUploadedReportDetails> createPatientUploadedReport(HttpServletRequest request, @Valid @RequestBody PatientUploadedReportReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        PatientUploadedReportDetails docAvailabilityDetails = patientUploadedReportUpsertServices.upsertPatientUploadedReport(actor, req);
        return ResponseEntity.ok(docAvailabilityDetails);
    }*/

    @PostMapping
    @Operation(summary = "Create Patient Uploaded Reports", description = "Create multiple Patient Uploaded Reports")
    public ResponseEntity<List<PatientUploadedReportDetails>> createPatientUploadedReport(
            HttpServletRequest request,
            @Valid @RequestBody List<PatientUploadedReportReq> reqList) {

//        CurrentActor actor = currentActorService.requireActorFromRequest(request);
//        CurrentActor currentPatient =  currentActorService.patientFromRequest(request);

        CurrentActor currentActor  = currentActorService.requireActorFromRequest(request);

        List<PatientUploadedReportDetails> details =
                patientUploadedReportUpsertServices.upsertPatientUploadedReport(currentActor, reqList);

        return ResponseEntity.ok(details);
    }


    @PostMapping("/{id}/update")
    @Operation(summary = "Update Patient Uploaded Report", description = "Update an existing patient  Uploaded Report record by ID")
    public ResponseEntity<PatientUploadedReportDetails> updatePatientUploadedReport(HttpServletRequest request, @PathVariable("id") Long id, @Valid @RequestBody PatientUploadedReportReq req) {
//        CurrentPatient staff = currentActorService.requirePatientFromRequest(request);
//        CurrentPatient currentPatient =  currentActorService.patientFromRequest(request);
        CurrentActor currentActor  = currentActorService.requireActorFromRequest(request);
        req.setPatientUploadedReportId(id);
        PatientUploadedReportDetails patientUploadedReportDetails = patientUploadedReportUpsertServices.upsertPatientUploadedReport(currentActor, req);
        return ResponseEntity.ok(patientUploadedReportDetails);
    }

    @Operation(summary = "delete patient report")
    @PostMapping("/{id}/delete")
    public ResponseEntity<PatientUploadedReportDetails> deletePatientReport(HttpServletRequest request, @PathVariable("id") Long id, @RequestBody(required = false) DeactivateEntityRequestPatientReport req) {
//        CurrentStaff staff = currentActorService.requireFromRequest(request);
//        CurrentPatient currentPatient =  currentActorService.patientFromRequest(request);
        CurrentActor currentActor  = currentActorService.requireActorFromRequest(request);
        PatientUploadedReportDetails res = patientUploadedReportUpsertServices.deactivatePatientReport(currentActor, id, req);
        return ResponseEntity.ok(res);
    }


    @PostMapping(value = "/upload/{patientId}/{reportType}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a patient report file")
    @ApiResponse( responseCode = "413",
            description = "File size exceeds allowed limit")
    public ResponseEntity<Map<String, String>> uploadReportFile(
            @Parameter(
                    description = "File to upload",
                    required = true,
                    content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE, schema = @Schema(type = "string", format = "binary")
                    )) @RequestParam("file") MultipartFile file , @PathVariable("patientId") String patientId, @PathVariable("reportType") String reportType) throws IOException {

        if (file.isEmpty()) {
            throw new RuntimeException("Empty file uploaded");
        }

        Map<String, String> response = patientUploadedReportService.uploadFile(file,patientId,reportType);

        return ResponseEntity.ok(response);
    }


    @Operation(summary = "get patient uploaded report by appointmentId")
    @GetMapping("/patientuploadedreport/{appointmentId}")
    public ResponseEntity<List<PatientUploadedReportDTO>> getPatientReportByAppointmentId(HttpServletRequest request, @PathVariable Long appointmentId) {
        List<PatientUploadedReportDTO> visitList = patientUploadedReportService.getPatientReportByAppointmentId(appointmentId);
        return ResponseEntity.ok(visitList);
    }

    @GetMapping("/downloadreport/{reportId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long reportId) throws Exception {

        PatientUploadedReport report = patientUploadedReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        Path path = Paths.get(report.getReportUrl());
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok()
//                .contentType(MediaType.parseMediaType(report.getFileType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + report.getReportName() + "\"")
                .body(resource);
    }

    @GetMapping("/viewreport/{reportId}")
    public ResponseEntity<Resource> viewReport(@PathVariable Long reportId) throws Exception {

        PatientUploadedReport report = patientUploadedReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        Path path = Paths.get(report.getReportUrl());
        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            throw new RuntimeException("File not found");
        }

        // 🔥 Detect content type
        String contentType = Files.probeContentType(path);
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
//                .contentType(MediaType.parseMediaType(report.getFileType()))
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + report.getReportName() + "\"")
                .body(resource);
    }


   /* @Operation(summary = "Get Report based on PatientId")
    @GetMapping("/{id}")
    public ResponseEntity<List<PatientUploadedReportDTO>> getPatientReportByPatientId(HttpServletRequest request, @PathVariable("id") Long patientId) {
        List<PatientUploadedReportDTO> visitList = patientUploadedReportService.getPatientReportByPatientId(patientId);
        return ResponseEntity.ok(visitList);
    }*/

   /* @Operation(summary = "Search reports with filters")
    @PostMapping("/search/{patientId}")
    public ResponseEntity<PageResponse<PatientUploadedReportDTO>> getPatientReportByPatientId(HttpServletRequest request,NotificationChannelSearchRequest searchRequest, @PathVariable("patientId") Long patientId) {
        var result = patientUploadedReportService.searchNotificationChannels(searchRequest,patientId);

        var response = new PageResponse<>(
                result.getContent().stream().map(PatientUploadedReportDTO::toDTO).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );

        return ResponseEntity.ok(response);
    }*/

    @Operation(summary = "Fetch patient uploaded reports with search & filters")
    @PostMapping("/patients/{patientId}/uploaded-reports/search")
    public ResponseEntity<PageResponse<PatientUploadedReportDTO>>
    getPatientUploadedReports(
            @PathVariable String patientId,
            @RequestBody PatientUploadedReportSearchRequest request
    ) {

        Page<PatientUploadedReport> page =
                patientUploadedReportService.searchReports(patientId, request);

        PageResponse<PatientUploadedReportDTO> response =
                new PageResponse<>(
                        page.getContent()
                                .stream()
                                .map(PatientUploadedReportDTO::toDTO)
                                .toList(),
                        page.getNumber(),
                        page.getSize(),
                        page.getTotalElements(),
                        page.getTotalPages(),
                        page.isLast()
                );

        return ResponseEntity.ok(response);
    }

    /*@GetMapping("/reports/{reportId}")
    public ResponseEntity<Resource> getReport(@PathVariable Long reportId) throws MalformedURLException {
        // 1. Load the file (from File System, DB, or Cloud Storage)

        PatientUploadedReport report = patientUploadedReportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        Path path = Paths.get(report.getReportUrl());

        Resource resource = new UrlResource(path.toUri());

        // 2. Determine the content type (PDF, PNG, JPG, etc.)
        String contentType = "application/JPEG"; // Or dynamically via Files.probeContentType(path)

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                // "inline" tells the browser to try and display it, not download it
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }*/



}
