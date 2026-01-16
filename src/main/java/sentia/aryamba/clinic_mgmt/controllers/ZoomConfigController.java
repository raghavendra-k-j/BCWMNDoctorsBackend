package sentia.aryamba.clinic_mgmt.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.meeting.models.ZoomTokenReq;
import sentia.aryamba.clinic_mgmt.modules.meeting.services.ZoomTokenGenerator;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/zoom-test-api")
@RequiredArgsConstructor
public class ZoomConfigController {

    private final ZoomTokenGenerator zoomTokenGenerator;

    @PostMapping("/generateMeetingUid-link")
    public ResponseEntity<?> generateLink(@Valid @RequestBody ZoomTokenReq req) {
        String token = zoomTokenGenerator.generateMeetingToken(req);
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

}
