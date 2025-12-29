package sentia.aryamba.clinic_mgmt.modules.auth.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.auth.dto.AuthRequest;
import sentia.aryamba.clinic_mgmt.modules.auth.dto.AuthResponse;
import sentia.aryamba.clinic_mgmt.modules.auth.dto.RefreshTokenRequest;
import sentia.aryamba.clinic_mgmt.modules.auth.service.UserService;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Authorization of the Users")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "To Login a User, return the AccessToken and RefreshToken")
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        // Validate username & password
        return userService.authenticate(request);
    }

    @Operation(summary = "To Get the New AccessToken once a Current AccessToken is expired with RefreshToken")
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, String>> refresh(@RequestBody RefreshTokenRequest request) {
        // Validate username & password
        Map<String, String> refreshedToken = userService.refreshToken(request.getRefreshToken());

        return ResponseEntity.ok(refreshedToken);
    }





}
