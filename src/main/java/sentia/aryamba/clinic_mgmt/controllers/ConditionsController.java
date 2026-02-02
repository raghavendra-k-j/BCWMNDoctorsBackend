package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.conditions.models.ConditionsDetails;
import sentia.aryamba.clinic_mgmt.modules.conditions.services.ConditionsService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.models.MedicalHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequestMapping("/conditions")
@RequiredArgsConstructor
public class ConditionsController {

    private final CurrentActorService currentActorService;
    private final ConditionsService conditionsService;



    @Operation(summary = "get conditions")
    @GetMapping("/{applicable}/{type}")
    public ResponseEntity<List<ConditionsDetails>> getConditions(HttpServletRequest request, @PathVariable String applicable, @PathVariable String type) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        List<ConditionsDetails> doctorNonWorkingDaysDetails = conditionsService.getConditions(actor, applicable, type);
        return ResponseEntity.ok(doctorNonWorkingDaysDetails);
    }
}
