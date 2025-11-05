package sentia.aryamba.clinic_mgmt.controllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityBranchService;

@RestController
@RequestMapping("/config")
@RequiredArgsConstructor
public class ConfigController {

    private final FacilityBranchService facilityBranchService;


    @GetMapping("/health")
    public ResponseEntity<?> ping() {
        var response = Map.of("status", "UP");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/facility-config")
    public ResponseEntity<FacilityConfig> getFacilityConfig(@RequestParam("facilityId") Long facilityId) {
        FacilityConfig env = facilityBranchService.getFacilityEnv(facilityId);
        return ResponseEntity.ok(env);
    }


    @GetMapping("/startup")
    public ResponseEntity<FacilityBranch> getFacilityBranchConfig(
        @RequestParam("facilityId") Long facilityId, 
        @RequestParam("branchId") Long branchId
    ) {
        FacilityBranch facilityBranch = facilityBranchService.getFacilityBranch(facilityId, branchId);
        return ResponseEntity.ok(facilityBranch);
    }

}
