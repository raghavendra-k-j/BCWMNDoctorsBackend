package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.session.models.PatientLoginReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.PatientLoginRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.PatientSessionUser;
import sentia.aryamba.clinic_mgmt.modules.session.services.PatientAuthService;

@RestController
@RequestMapping("/patient/auth")
@RequiredArgsConstructor
@Tag(name = "Patient Authentication", description = "Authentication operations for patients")
public class PatientAuthController {

    private final PatientAuthService authService;

    @Operation(summary = "Patient Login", description = "Authenticate patient and create a session")
    @PostMapping("/login")
    public ResponseEntity<PatientLoginRes> login(HttpServletRequest request, @Valid @RequestBody PatientLoginReq req) {
        PatientLoginRes res = authService.login(request, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Patient Logout", description = "End the current patient session")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get Current Patient", description = "Return current session user details")
    @GetMapping("/me")
    public ResponseEntity<PatientSessionUser> me(HttpServletRequest request) {
        PatientSessionUser user = authService.getSessionDetails(request);
        return ResponseEntity.ok(user);
    }
}

