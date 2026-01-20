package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityBranchService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgUiData;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/config")
@RequiredArgsConstructor
public class ConfigController {

    private final FacilityBranchService facilityBranchService;
    private final CurrentActorService currentActorService;
    private final PgConfigHelper pgConfigHelper;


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

    /**
     * Get payment gateway ui data for checkout.
     * Code Review: COMPLETED
     */
    @Operation(summary = "Get Payment Gateway UI Data for Checkout")
    @GetMapping("/{facilityId}/pg-ui-data")
    public ResponseEntity<PgUiData> getPgUiData(@PathVariable("facilityId") Long facilityId, HttpServletRequest servletRequest) {
        CurrentActor actor = currentActorService.actorFromRequest(servletRequest);
        var config = pgConfigHelper.getPgUiData(facilityId);
        return ResponseEntity.ok(config);
    }

}
