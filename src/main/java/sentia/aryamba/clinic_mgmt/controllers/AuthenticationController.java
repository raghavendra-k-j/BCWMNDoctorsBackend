package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.AuthHelper;
import sentia.aryamba.clinic_mgmt.modules.session.services.PatientAuthService;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAuthService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Unified authentication operations for Staff and Patients")
public class AuthenticationController {

    private final StaffAuthService staffAuthService;
    private final PatientAuthService patientAuthService;
    private final AuthHelper authHelper;
    private final RequestMetaDataHelper requestMetaDataHelper;

    //#region Staff Authentication

    @Operation(summary = "Staff Login", description = "Authenticate staff member and create a session")
    @PostMapping("/staff/login")
    public ResponseEntity<StaffLoginRes> staffLogin(HttpServletRequest request, @Valid @RequestBody StaffLoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        StaffLoginRes res = staffAuthService.login(metadata, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Staff Logout", description = "End the current staff session")
    @PostMapping("/staff/logout")
    public ResponseEntity<Void> staffLogout(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        staffAuthService.logout(details);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get Current Staff", description = "Return current staff session details")
    @GetMapping("/staff/me")
    public ResponseEntity<StaffSessionUser> getCurrentStaff(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        StaffSessionUser user = staffAuthService.getSessionDetails(details);
        return ResponseEntity.ok(user);
    }

    //#endregion

    //#region Patient Authentication

    @Operation(summary = "Patient Login", description = "Authenticate patient and create a session")
    @PostMapping("/patient/login")
    public ResponseEntity<PatientLoginRes> patientLogin(HttpServletRequest request, @Valid @RequestBody PatientLoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        PatientLoginRes res = patientAuthService.login(metadata, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Patient Logout", description = "End the current patient session")
    @PostMapping("/patient/logout")
    public ResponseEntity<Void> patientLogout(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        patientAuthService.logout(details);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get Current Patient", description = "Return current patient session details")
    @GetMapping("/patient/me")
    public ResponseEntity<PatientSessionUser> getCurrentPatient(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        PatientSessionUser user = patientAuthService.getSessionDetails(details);
        return ResponseEntity.ok(user);
    }

    //#endregion


}