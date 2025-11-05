package sentia.aryamba.clinic_mgmt.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityReq;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.CreateFacilityRes;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.CreateFacilityService;

@RequestMapping("/facility-signup")
@RestController
@RequiredArgsConstructor
public class FacilitySignUp {

    private final CreateFacilityService createFacilityService;

    @PostMapping("/initiate")
    public ResponseEntity<CreateFacilityRes> signup(@RequestBody CreateFacilityReq req) {
        CreateFacilityRes res = createFacilityService.createFacility(req);
        return ResponseEntity.ok(res);
    }
}
