package sentia.aryamba.clinic_mgmt.modules.patientanc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.patientanc.dto.ANCDTO;
import sentia.aryamba.clinic_mgmt.modules.patientanc.dto.ANCDTOResponse;
import sentia.aryamba.clinic_mgmt.modules.patientanc.entity.ANC;
import sentia.aryamba.clinic_mgmt.modules.patientanc.service.interfaces.ANCCURDServices;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto.ObstetricHistoryDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.dto.ObstetricHistoryResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.patientobstetrichistory.entity.ObstetricHistory;

@RestController
@RequestMapping("/anc")
@Tag(name = "anc" , description = "curd of anc")
public class ANCController {

    //RKJ: 17-11-2025 Commented to resolve SWagger Endpoints not loading issue
//    @Autowired
//    private ANCCURDServices anccurdServices;

//    @Autowired
//    public ANCController (ANCCURDServices anccurdServices)
//    {
//        this.anccurdServices = anccurdServices;
//    }

   /* @Operation(summary = "Create a new anc ")
    @PostMapping
    public ResponseEntity<ANCDTO> createANC(@Valid @RequestBody ANCDTO requestDTO) {
        ANC patient = ANCDTOResponse.toEntity(requestDTO, true);
        ANC saved = anccurdServices.createANC(patient);
        return ResponseEntity.ok(ANCDTOResponse.toDTO(saved));
    }*/


}
