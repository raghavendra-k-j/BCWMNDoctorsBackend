package sentia.aryamba.clinic_mgmt.modules.patientlabrecords.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.dto.LabRecordDTO;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.dto.LabRecordResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.entity.LabRecords;
import sentia.aryamba.clinic_mgmt.modules.patientlabrecords.service.interfaces.LabRecordCURDServices;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto.ObstetricHistoryDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto.ObstetricHistoryResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity.ObstetricHistory;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.service.interfaces.ObstetricHistoryCURDService;

import java.util.List;

@RestController
@RequestMapping("/labRecord")
@Tag(name = "LabRecord", description = "CRUD of Lab records")
public class LabRecordController {

    @Autowired
    private LabRecordCURDServices labRecordCURDServices;
//    private ObstetricHistoryService obstetricHistoryService;


    @Autowired
    public LabRecordController(LabRecordCURDServices obstetricHistoryCURDServiceService) {
        this.labRecordCURDServices = labRecordCURDServices;
//        this.obstetricHistoryService = obstetricHistoryService;
    }

    @Operation(summary = "Create a new labrecord ")
    @PostMapping
    public ResponseEntity<LabRecordDTO> createObstetricHistory(@Valid @RequestBody LabRecordDTO requestDTO) {
        LabRecords patient = LabRecordResponseDTO.toEntity(requestDTO, true);
        LabRecords saved = labRecordCURDServices.createLabRecord(patient);
        return ResponseEntity.ok(LabRecordResponseDTO.toDTO(saved));
    }

    @Operation(summary = "Get all Obstetric History for a patient")
    @GetMapping("/allobstetrichistoryforwomanId/{visWomanId}")
    public ResponseEntity<List<LabRecordDTO>> getAllObstetricHistoryForaPatient(@PathVariable String visWomanId) {
        List<LabRecords> userRoles = labRecordCURDServices.findLabRecordByWomanId(visWomanId);
        List<LabRecordDTO> dtos = userRoles.stream()
                .map(LabRecordResponseDTO::toDTO)
                .toList();
        return ResponseEntity.ok(dtos);
    }
}
