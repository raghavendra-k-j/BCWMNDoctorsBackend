package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.entity.PatientUploadedReport;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.services.PatientUploadedReportService;
import sentia.aryamba.clinic_mgmt.modules.patientreports.services.PatientUploadedReportUpsertServices;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitListItemDTO;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryStaffsReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;

import java.io.File;
import java.io.IOException;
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

    private final CurrentStaffService currentStaffService;
    private final PatientUploadedReportService patientUploadedReportService;
    private final PatientUploadedReportUpsertServices patientUploadedReportUpsertServices;

   /* @PostMapping
    @Operation(summary = "Create Patient Uploaded Report", description = "Create a Patient Uploaded Report")
    public ResponseEntity<PatientUploadedReportDetails> createPatientUploadedReport(HttpServletRequest request, @Valid @RequestBody PatientUploadedReportReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PatientUploadedReportDetails docAvailabilityDetails = patientUploadedReportUpsertServices.upsertPatientUploadedReport(actor, req);
        return ResponseEntity.ok(docAvailabilityDetails);
    }*/

    @PostMapping
    @Operation(summary = "Create Patient Uploaded Reports", description = "Create multiple Patient Uploaded Reports")
    public ResponseEntity<List<PatientUploadedReportDetails>> createPatientUploadedReport(
            HttpServletRequest request,
            @Valid @RequestBody List<PatientUploadedReportReq> reqList) {

        CurrentStaff actor = currentStaffService.requireFromRequest(request);

        List<PatientUploadedReportDetails> details =
                patientUploadedReportUpsertServices.upsertPatientUploadedReport(actor, reqList);

        return ResponseEntity.ok(details);
    }


    @PostMapping("/{id}/update")
    @Operation(summary = "Update Patient Uploaded Report", description = "Update an existing patient  Uploaded Report record by ID")
    public ResponseEntity<PatientUploadedReportDetails> updatePatientUploadedReport(HttpServletRequest request, @PathVariable("id") Long id, @Valid @RequestBody PatientUploadedReportReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setPatientUploadedReportId(id);
        PatientUploadedReportDetails patientUploadedReportDetails = patientUploadedReportUpsertServices.upsertPatientUploadedReport(staff, req);
        return ResponseEntity.ok(patientUploadedReportDetails);
    }

    @Operation(summary = "delete patient report")
    @PostMapping("/{id}/delete")
    public ResponseEntity<PatientUploadedReportDetails> deletePatientReport(HttpServletRequest request, @PathVariable("id") Long id, @Valid @RequestBody DeactivateEntityReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        PatientUploadedReportDetails res = patientUploadedReportUpsertServices.deactivatePatientReport(staff, id, req);
        return ResponseEntity.ok(res);
    }


    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a patient report file")
    public ResponseEntity<Map<String, String>> uploadReportFile(
            @Parameter(
                    description = "File to upload",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(type = "string", format = "binary")
                    ))
            @RequestParam("file") MultipartFile file
    ) throws IOException {


        if (file.isEmpty()) {
            throw new RuntimeException("Empty file uploaded");
        }

        // Base upload directory on server
        String uploadDir = "C:\\Sentiacare";  // CHANGE as needed

        // Ensure folder exists
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Generate unique filename
        String originalName = file.getOriginalFilename();
        String extension = "";

        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf("."));
        }

        String generatedFileName = UUID.randomUUID().toString() + extension;

        // Full path
        Path destination = Paths.get(uploadDir +"\\"+ generatedFileName);

        // Save file to server
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        // Return file info
        Map<String, String> response = new HashMap<>();
        response.put("fileName", generatedFileName);
        response.put("filePath", destination.toString());
        response.put("url", "/api/reports/download/" + generatedFileName);

        return ResponseEntity.ok(response);
    }


    @Operation(summary = "get patient uploaded report by appointmentId")
    @GetMapping("/patientuploadedreport/{appointmentId}")
    public ResponseEntity<List<PatientUploadedReport>> getPatientReportByAppointmentId(HttpServletRequest request, @PathVariable Long appointmentId) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        List<PatientUploadedReport> visitList = patientUploadedReportService.getPatientReportByAppointmentId(appointmentId);
        return ResponseEntity.ok(visitList);
    }
}
