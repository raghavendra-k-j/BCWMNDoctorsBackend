package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityConfig;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityBranchService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGUIConfig;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/config")
@RequiredArgsConstructor
public class ConfigController {

    private final FacilityBranchService facilityBranchService;
    private final CurrentActorService currentActorService;
    private final PGConfigHelper pgConfigHelper;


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
     * Get payment gateway ui configuration for checkout.
     */
    @Operation(summary = "Get Payment Gateway UI Configuration for Checkout")
    @GetMapping("/pg-ui-config")
    public ResponseEntity<PGUIConfig> getPGUIConfig(HttpServletRequest servletRequest) {
        CurrentActor actor = currentActorService.actorFromRequest(servletRequest);
        var config = pgConfigHelper.getPGUIConfig(actor.getFacilityId());
        return ResponseEntity.ok(config);
    }

}
