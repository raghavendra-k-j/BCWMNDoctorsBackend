package sentia.aryamba.clinic_mgmt.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.password.service.OtpService;

import java.util.Map;

@RestController
@RequestMapping("/api/otp")
@RequiredArgsConstructor
public class OtpController {

    private final OtpService otpService;

    @PostMapping("/send")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(otpService.generateOtp(req.get("email")));
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateOtp(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(otpService.validateOtp(
                req.get("email"),
                req.get("otp")
        ));
    }
}
