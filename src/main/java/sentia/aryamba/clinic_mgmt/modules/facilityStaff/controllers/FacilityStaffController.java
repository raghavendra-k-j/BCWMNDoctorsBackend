package sentia.aryamba.clinic_mgmt.modules.facilityStaff.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.FacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.PutFacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.responses.FacilityStaffResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests.GetFacilityStaffRequestDTO;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.service.FacilityStaffServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/facilityStaff")
@Tag(name = "Facility Staff", description = "CRUD of Facility Staffs")
public class FacilityStaffController {

  @Autowired private FacilityStaffServiceImpl facilityStaffService;

  @Operation(summary = "Create a new Staff for a Facility")
  @PostMapping
  public ResponseEntity<FacilityStaffResponseDTO> createFacilityStaff(
      @Valid @RequestBody FacilityStaffRequestDTO requestDTO) {
    FacilityStaffResponseDTO response = facilityStaffService.create(requestDTO);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }


  @Operation(summary = "Get List of All the Staff or Specific Facility Staff")
  @GetMapping
  public ResponseEntity<List<FacilityStaffResponseDTO>> getFacilityStaff(
      @RequestBody(required = false) GetFacilityStaffRequestDTO request) {
    return ResponseEntity.ok(facilityStaffService.getFacilityStaffs(request));
  }

  @Operation(summary = "Update a Specific Staff using the UserId")
  @PutMapping
  public ResponseEntity<FacilityStaffResponseDTO> updateFacilityStaff(
      @Valid @RequestBody PutFacilityStaffRequestDTO requestDTO) {
    FacilityStaffResponseDTO response = facilityStaffService.updateFacilityStaff(requestDTO);
    return ResponseEntity.ok(response);
  }
}
