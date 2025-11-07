package sentia.aryamba.clinic_mgmt.modules.patientvisits.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.dto.VisitsDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.dto.VisitsResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.entity.Visits;
import sentia.aryamba.clinic_mgmt.modules.patientvisits.service.interfaces.VisitsCURDServices;

import java.util.List;

@RestController
@RequestMapping("/visits")
@Tag(name = "Visits", description = "CRUD of Visits")
public class VisitsController {


    @Autowired
    private VisitsCURDServices visitsCURDServices;
//    private ObstetricHistoryService obstetricHistoryService;


    @Autowired
    public VisitsController(VisitsCURDServices visitsCURDServices) {
        this.visitsCURDServices = visitsCURDServices;
//        this.obstetricHistoryService = obstetricHistoryService;
    }

    @Operation(summary = "Create a new visit ")
    @PostMapping
    public ResponseEntity<VisitsDTO> createVisits(@Valid @RequestBody VisitsDTO requestDTO) {
        Visits visits = VisitsResponseDTO.toEntity(requestDTO, true);
        Visits saved = visitsCURDServices.createVisits(visits);
        return ResponseEntity.ok(VisitsResponseDTO.toDTO(saved));
    }

    @Operation(summary = "Get all visits for a patient")
    @GetMapping("/allvisitsforwomanId/{visWomanId}")
    public ResponseEntity<List<VisitsDTO>> getAllVisitsForaPatient(@PathVariable String visWomanId) {
        List<Visits> visits = visitsCURDServices.findVisitsByWomanId(visWomanId);
        List<VisitsDTO> dtos = visits.stream()
                .map(VisitsResponseDTO::toDTO)
                .toList();
        return ResponseEntity.ok(dtos);
    }
}
