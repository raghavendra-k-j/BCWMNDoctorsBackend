package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.ChangePasswordReq;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.ChangePasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Unified authentication operations for Staff and Patients")
public class AuthenticationController {

    private final StaffAuthService staffAuthService;
    private final PatientAuthService patientAuthService;
    private final AuthHelper authHelper;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final ChangePasswordService changePasswordService;
    private final CurrentActorService currentActorService;
    private final TokenAuthService tokenAuthService;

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

    @Operation(summary = "Change Staff Password", description = "Change password for the currently logged-in staff member")
    @PostMapping("/staff/change-password")
    public ResponseEntity<Void> changeStaffPassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordReq req) {
        CurrentStaff currentStaff = currentActorService.requireStaffFromRequest(request);
        changePasswordService.changePasswordForStaff(currentStaff, req);
        return ResponseEntity.noContent().build();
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

    @Operation(summary = "Change Patient Password", description = "Change password for the currently logged-in patient")
    @PostMapping("/patient/change-password")
    public ResponseEntity<Void> changePatientPassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordReq req) {
        CurrentPatient currentPatient = currentActorService.requirePatientFromRequest(request);
        changePasswordService.changePasswordForPatient(currentPatient, req);
        return ResponseEntity.noContent().build();
    }

    //#endregion

    //#region Token Authentication

    @Operation(summary = "Staff Token Login")
    @PostMapping("/staff/token-login")
    public ResponseEntity<StaffLoginRes> staffTokenLogin(HttpServletRequest request, @Valid @RequestBody TokenLoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        StaffLoginRes res = tokenAuthService.loginStaffWithToken(metadata, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Patient Token Login")
    @PostMapping("/patient/token-login")
    public ResponseEntity<PatientLoginRes> patientTokenLogin(HttpServletRequest request, @Valid @RequestBody TokenLoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        PatientLoginRes res = tokenAuthService.loginPatientWithToken(metadata, req);
        return ResponseEntity.ok(res);
    }

    //#endregion

    @Operation(summary = "Check Identifier", description = "Check if an identifier exists for a given user type")
    @PostMapping("/check-identifier")
    public ResponseEntity<Map<String, Boolean>> checkIdentifier(@Valid @RequestBody CheckIdentifierReq req) {
        boolean exists = false;
        if (req.getUserType() == UserType.STAFF) {
            exists = staffAuthService.doesIdentifierExist(req.getFacilityId(), req.getIdentifier());
        } else if (req.getUserType() == UserType.PATIENT) {
            exists = patientAuthService.doesIdentifierExist(req.getFacilityId(), req.getIdentifier());
        }

        return ResponseEntity.ok(Collections.singletonMap("exists", exists));
    }
}
