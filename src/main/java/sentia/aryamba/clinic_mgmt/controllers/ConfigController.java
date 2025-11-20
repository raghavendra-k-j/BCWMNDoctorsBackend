package sentia.aryamba.clinic_mgmt.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityBranchService;

@RestController
@RequestMapping("/config")
@RequiredArgsConstructor
public class ConfigController {

    private final FacilityBranchService facilityBranchService;


    /**
     * Get the facility configuration for a given facility ID.
     *
     * @param facilityId The ID of the facility.
     * @return The facility configuration.
     */
    @GetMapping("/facility-config")
    public ResponseEntity<FacilityConfig> getFacilityConfig(@RequestParam("facilityId") Long facilityId) {
        FacilityConfig env = facilityBranchService.getFacilityEnv(facilityId);
        return ResponseEntity.ok(env);
    }

}
