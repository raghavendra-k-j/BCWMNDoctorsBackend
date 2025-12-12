package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffLoginReq;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffLoginRes;
import sentia.aryamba.clinic_mgmt.modules.session.models.StaffSessionUser;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAuthService;

@RestController
@RequestMapping("/staff/auth")
@RequiredArgsConstructor
@Tag(name = "Staff Authentication", description = "Authentication operations for staff members")
public class StaffAuthController {

    private final StaffAuthService authService;

    @Operation(summary = "Staff Login", description = "Authenticate staff member and create a session")
    @PostMapping("/login")
    public ResponseEntity<StaffLoginRes> login(HttpServletRequest request, @Valid @RequestBody StaffLoginReq req) {
        StaffLoginRes res = authService.login(request, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Staff Logout", description = "End the current staff session")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get Current Staff", description = "Return current session user details")
    @GetMapping("/me")
    public ResponseEntity<StaffSessionUser> me(HttpServletRequest request) {
        StaffSessionUser user = authService.getSessionDetails(request);
        return ResponseEntity.ok(user);
    }
}

