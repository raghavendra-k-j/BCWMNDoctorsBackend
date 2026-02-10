package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.commons.models.PagedRes;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.ChangePasswordReq;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.PasswordChangeService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientDetails;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientListItem;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientSignUpResponse;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.PatientUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.models.QueryPatientsReq;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientProfilePictureService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.QueryPatientsService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@RestController
@RequestMapping("/v2/patients")
@RequiredArgsConstructor
@Tag(name = "Patient Management", description = "Operations related to patient management")
public class PatientMgmtController {

    private final CurrentActorService currentActorService;
    private final QueryPatientsService queryPatientsService;
    private final PatientUpsertService patientUpsertService;
    private final PatientProfilePictureService patientProfilePictureService;
    private final PasswordChangeService passwordChangeService;

    @PostMapping("/query")
    @Operation(summary = "Query Patients", description = "Query patient records with filtering and pagination")
    public ResponseEntity<PagedRes<PatientListItem>> query(HttpServletRequest request, @RequestBody QueryPatientsReq req) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        PagedRes<PatientListItem> res = queryPatientsService.queryPatients(actor, req);
        return ResponseEntity.ok(res);
    }

    @PostMapping
    @Operation(summary = "Create Patient", description = "Create a new patient record")
    public ResponseEntity<PatientDetails> createPatient(HttpServletRequest request, @Valid @RequestBody PatientUpsertReq req) {
//        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        CurrentActor actor = currentActorService.actorFromRequest(request);
        PatientDetails patientDetails = patientUpsertService.upsertPatient(actor, req);
        return ResponseEntity.ok(patientDetails);
    }

    @PostMapping("/patient-signup")
    @Operation(summary = "Patient Sign Up", description = "Patient self-registration with token returned")
    public ResponseEntity<PatientSignUpResponse> patientSignUp(HttpServletRequest request, @Valid @RequestBody PatientUpsertReq req) {
        CurrentActor actor = currentActorService.actorFromRequest(request);
        PatientSignUpResponse response = patientUpsertService.patientSignUp(actor, req);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{patientId}/update-profile-picture")
    @Operation(summary = "Update Profile Picture", description = "Update a patient's profile picture")
    public ResponseEntity<PatientDetails> updateProfilePicture(HttpServletRequest request, @PathVariable String patientId, @RequestParam(value = "file", required = false) MultipartFile file) {
//        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        CurrentActor actor = currentActorService.actorFromRequest(request);
        PatientDetails updated = patientProfilePictureService.updateProfilePicture(actor, patientId, file);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/{patientId}")
    @Operation(summary = "Get Patient Details", description = "Retrieve detailed information of a patient by ID")
    public ResponseEntity<?> getPatientDetailsById(HttpServletRequest request, @PathVariable String  patientId) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        PatientDetails patientDetail = queryPatientsService.getPatientDetailsById(actor, patientId);
        return ResponseEntity.ok(patientDetail);
    }

    @PostMapping("/{patientId}/update")
    @Operation(summary = "Update Patient", description = "Update an existing patient record by patient ID")
    public ResponseEntity<PatientDetails> updatePatient(HttpServletRequest request, @PathVariable("patientId") String patientId, @Valid @RequestBody PatientUpsertReq req) {
//        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        req.setPatientId(patientId);
        PatientDetails patientDetails = patientUpsertService.upsertPatient(actor, req);
        return ResponseEntity.ok(patientDetails);
    }

    @PostMapping("/{patientId}/deactivate")
    @Operation(summary = "Deactivate Patient", description = "Deactivate a patient with a reason")
    public ResponseEntity<PatientDetails> deactivatePatient(HttpServletRequest request, @PathVariable("patientId") String patientId, @Valid @RequestBody DeactivateEntityReq req) {
//        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        var patientDetails = patientUpsertService.deactivatePatient(actor, patientId, req.getReason());
        return ResponseEntity.ok(patientDetails);
    }

    @PostMapping("/{patientId}/change-password")
    @Operation(summary = "Change Patient Password")
    public ResponseEntity<Void> changePatientPassword(HttpServletRequest request, @PathVariable("patientId") String patientId, @Valid @RequestBody ChangePasswordReq req) {
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        passwordChangeService.changePasswordForPatient(actor, UserType.PATIENT, patientId, req);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/add-profile-picture")
    @Operation(summary = "add Profile Picture", description = "add a patient's profile picture")
    public String addProfilePicture(HttpServletRequest request,@RequestParam(value = "file", required = false) MultipartFile file) {
//        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        CurrentActor actor = currentActorService.requireActorFromRequest(request);
        String url = patientProfilePictureService.addProfilePicture(actor, file);
        return url;
    }

}
