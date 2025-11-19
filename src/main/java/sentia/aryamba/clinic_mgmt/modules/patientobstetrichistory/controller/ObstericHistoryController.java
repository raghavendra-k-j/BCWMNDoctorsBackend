/*
package sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto.ObstetricHistoryDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto.ObstetricHistoryResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity.ObstetricHistory;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.service.interfaces.ObstetricHistoryCURDService;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.service.interfaces.ObstetricHistoryService;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

import java.util.List;

@RestController
@RequestMapping("/obstetricHistory")
@Tag(name = "Obstetric History", description = "CRUD of Obstetric History")
public class ObstericHistoryController {

    @Autowired
    private ObstetricHistoryCURDService obstetricHistoryCURDServiceService;
//    private ObstetricHistoryService obstetricHistoryService;


    @Autowired
    public ObstericHistoryController(ObstetricHistoryCURDService obstetricHistoryCURDServiceService) {
        this.obstetricHistoryCURDServiceService = obstetricHistoryCURDServiceService;
//        this.obstetricHistoryService = obstetricHistoryService;
    }

    @Operation(summary = "Create a new obstetric history ")
    @PostMapping
    public ResponseEntity<ObstetricHistoryDTO> createObstetricHistory(@Valid @RequestBody ObstetricHistoryDTO requestDTO) {
        ObstetricHistory patient = ObstetricHistoryResponseDTO.toEntity(requestDTO, true);
        ObstetricHistory saved = obstetricHistoryCURDServiceService.createObstetricHistory(patient);
        return ResponseEntity.ok(ObstetricHistoryResponseDTO.toDTO(saved));
    }

    @Operation(summary = "Get all Obstetric History for a patient")
    @GetMapping("/allobstetrichistoryforwomanId/{obsWomanid}")
    public ResponseEntity<List<ObstetricHistoryDTO>> getAllObstetricHistoryForaPatient( @PathVariable String obsWomanid) {
        List<ObstetricHistory> userRoles = obstetricHistoryCURDServiceService.findObstetricHistoryByWomanId(obsWomanid);
        List<ObstetricHistoryDTO> dtos = userRoles.stream()
                .map(ObstetricHistoryResponseDTO::toDTO)
                .toList();
        return ResponseEntity.ok(dtos);
    }
}
*/
