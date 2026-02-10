package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.CompleteVisitDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionDetailsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.PrescriptionReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.models.VisitHistoryUpsertReq;
import sentia.aryamba.clinic_mgmt.modules.patientvisit.services.VisitHistoryUpsertService;
import sentia.aryamba.clinic_mgmt.modules.prescription.services.PrescriptionUpsertServices;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

@RestController
@RequestMapping("/api/visit-history")
@RequiredArgsConstructor
public class PrescriptionController {

    private final CurrentActorService currentActorService;
    private final PrescriptionUpsertServices prescriptionUpsertServices;

    /*@PostMapping
    @Operation(summary = "Create Prescription", description = "Create Prescription")
    public ResponseEntity<PrescriptionDetailsDTO> createVisitHistory(HttpServletRequest request, @Valid @RequestBody PrescriptionReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        PrescriptionDetailsDTO details = prescriptionUpsertServices.upsertVisitHistory(actor, req);
        return ResponseEntity.ok(details);
    }*/
}
