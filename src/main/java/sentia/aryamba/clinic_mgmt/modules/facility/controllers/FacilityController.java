package sentia.aryamba.clinic_mgmt.modules.facility.controllers;



import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilityDTO;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilitySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilityResponseDto;
import sentia.aryamba.clinic_mgmt.modules.facility.service.FacilityServiceImpl;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityCRUDService;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/facilities")
@Tag(name = "Facility Management", description = "Operations for managing facilities")
public class FacilityController {

    private final FacilityCRUDService facilityCRUDService;
    private final FacilityService facilityService;

    @Autowired
    public FacilityController(FacilityCRUDService facilityCRUDService, FacilityService facilityService) {
        this.facilityCRUDService = facilityCRUDService;
        this.facilityService = facilityService;
    }

    //  Create Facility
    @Operation(summary = "Create a new facility")
    @PostMapping
    public ResponseEntity<FacilityDTO> createFacility(@Valid @RequestBody FacilityDTO facilityDTO) {
        // Don’t set facilityId here; DB will generate it
        Facility facility = FacilityResponseDto.toEntity(facilityDTO, true);
        facility.setFacilityId(null); // Ensure it's  null
        Facility saved = facilityCRUDService.createFacility(facility);
        return ResponseEntity.ok(FacilityResponseDto.toDTO(saved));
    }

    // Update Facility
    @Operation(summary = "Update a facility by ID")
    @PutMapping("/{facilityId}")
    public ResponseEntity<FacilityDTO> updateFacility(
            @PathVariable Integer facilityId,
            @Valid @RequestBody FacilityDTO facilityDTO) {
        Facility facility = FacilityResponseDto.toEntity(facilityDTO, false);
        facility.setFacilityId(facilityId); // set manually from URL
        Facility updated = facilityCRUDService.updateFacility(facilityId, facility);
        return ResponseEntity.ok(FacilityResponseDto.toDTO(updated));
    }

    // Get Facility by ID
    @Operation(summary = "Get a facility by ID")
    @GetMapping("/{facilityId}")
    public ResponseEntity<FacilityDTO> getFacilityById(@PathVariable Integer facilityId) {
        Facility facility = facilityCRUDService.getFacilityById(facilityId);
        return ResponseEntity.ok(FacilityResponseDto.toDTO(facility));
    }

    /*// Get All Facilities (without pagination)

    @GetMapping
    public ResponseEntity<List<FacilityDTO>> getAllFacilities() {
        List<FacilityDTO> dtoList = facilityCRUDService.getAllFacilities()
                .stream()
                .map(FacilityResponseDto::toDTO)
                .toList();
        return ResponseEntity.ok(dtoList);
    }*/

    // Get All Facilities (with pagination)
    @Operation(summary = "Get all facilities")
    @GetMapping
    public ResponseEntity<PageResponse<FacilityDTO>> getAllFacilities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Facility> facilitiesPage = facilityCRUDService.getAllFacilities(page, size);

        var response = new PageResponse<>(
                facilitiesPage.getContent().stream()
                        .map(FacilityResponseDto::toDTO)
                        .toList(),
                facilitiesPage.getNumber(),
                facilitiesPage.getSize(),
                facilitiesPage.getTotalElements(),
                facilitiesPage.getTotalPages(),
                facilitiesPage.isLast()
        );

        return ResponseEntity.ok(response);
    }

    // Dynamic Search
    @Operation(summary = "Search facilities with filters")
    @PostMapping("/search")
    public ResponseEntity<PageResponse<FacilityDTO>> searchFacilities(@RequestBody FacilitySearchRequest request) {
        var result = facilityService.searchFacilities(request);

        var response = new PageResponse<>(
                result.getContent().stream().map(FacilityResponseDto::toDTO).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );

        return ResponseEntity.ok(response);
    }




}
