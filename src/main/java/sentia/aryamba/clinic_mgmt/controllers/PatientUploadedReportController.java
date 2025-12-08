package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.models.DoctorAvailabilityUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportDetails;
import sentia.aryamba.clinic_mgmt.modules.patientreports.models.PatientUploadedReportReq;
import sentia.aryamba.clinic_mgmt.modules.patientreports.services.PatientUploadedReportService;
import sentia.aryamba.clinic_mgmt.modules.patientreports.services.PatientUploadedReportUpsertServices;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.QueryStaffsReq;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.RoleDetails;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffListItem;

@RestController
@RequestMapping("/patient/patientuploadedreport")
@RequiredArgsConstructor
public class PatientUploadedReportController {

    private final CurrentStaffService currentStaffService;
    private final PatientUploadedReportService patientUploadedReportService;
    private final PatientUploadedReportUpsertServices patientUploadedReportUpsertServices;

    @PostMapping
    @Operation(summary = "Create Patient Uploaded Report", description = "Create a Patient Uploaded Report")
    public ResponseEntity<PatientUploadedReportDetails> createPatientUploadedReport(HttpServletRequest request, @Valid @RequestBody PatientUploadedReportReq req) {
        CurrentStaff actor = currentStaffService.requireFromRequest(request);
        PatientUploadedReportDetails docAvailabilityDetails = patientUploadedReportUpsertServices.upsertPatientUploadedReport(actor, req);
        return ResponseEntity.ok(docAvailabilityDetails);
    }

    @PostMapping("/{id}/update")
    @Operation(summary = "Update Patient Uploaded Report", description = "Update an existing patient  Uploaded Report record by ID")
    public ResponseEntity<PatientUploadedReportDetails> updatePatientUploadedReport(HttpServletRequest request, @PathVariable("id") Long id, @Valid @RequestBody PatientUploadedReportReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setId(id);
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


}
