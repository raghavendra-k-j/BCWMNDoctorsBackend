package sentia.aryamba.clinic_mgmt.controllers;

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
public class StaffAuthController {

    private final StaffAuthService authService;

    // Sign in and create a session
    @PostMapping("/login")
    public ResponseEntity<StaffLoginRes> login(@Valid @RequestBody StaffLoginReq req) {
        StaffLoginRes res = authService.login(req);
        return ResponseEntity.ok(res);
    }

    // End the current session (Authorization header required)
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }

    // Return current session user (Authorization header required)
    @GetMapping("/me")
    public ResponseEntity<StaffSessionUser> me(HttpServletRequest request) {
        StaffSessionUser user = authService.getSessionDetails(request);
        return ResponseEntity.ok(user);
    }
}
