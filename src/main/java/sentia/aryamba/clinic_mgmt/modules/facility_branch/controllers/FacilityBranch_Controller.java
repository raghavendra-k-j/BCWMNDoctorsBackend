package sentia.aryamba.clinic_mgmt.modules.facility_branch.controllers;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranchResponse;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranch_DTO;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranch_ResponseDto;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.FacilityBranch_SearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.service.BranchService;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.service.FacilityBranch_CRUDService;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.service.FacilityBranch_Service;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/facilitybranch")
@Tag(name = "Facility Branch Management", description = "Operations for managing facility Branch")
public class FacilityBranch_Controller {

    private final FacilityBranch_CRUDService facilityBranchCrudService;
    private final FacilityBranch_Service facilityBranchService;
    private final BranchService branchService;
/*
    @Autowired
    public FacilityBranch_Controller(FacilityBranch_CRUDService facilityBranchCrudService, FacilityBranch_Service facilityBranchService) {
        this.facilityBranchCrudService = facilityBranchCrudService;
        this.facilityBranchService = facilityBranchService;
    }*/

    //  Create Facility
    @Operation(summary = "Create a new facility")
    @PostMapping
    public ResponseEntity<FacilityBranch_DTO> createFacilityBranch(@Valid @RequestBody FacilityBranch_DTO facilityDTO) {
        // Don’t set facilityId here; DB will generateMeetingUid it
        FacilityBranch facilityBranch = FacilityBranch_ResponseDto.toEntity(facilityDTO, true);
        facilityBranch.setBranchId(null); // Ensure it's  null
        FacilityBranch saved = facilityBranchCrudService.createFacilityBranch(facilityBranch);
        return ResponseEntity.ok(FacilityBranch_ResponseDto.toDTO(saved));
    }

    // Update Facility
    @Operation(summary = "Update a facility by ID")
    @PutMapping("/{branchId}")
    public ResponseEntity<FacilityBranch_DTO> updateFacilityBranch(
            @PathVariable Integer branchId,
            @Valid @RequestBody FacilityBranch_DTO facilityBranchDto) {
        FacilityBranch facilityBranch = FacilityBranch_ResponseDto.toEntity(facilityBranchDto, false);
        facilityBranch.setFacilityId(branchId); // set manually from URL
        FacilityBranch updated = facilityBranchCrudService.updateFacilityBranch(branchId, facilityBranch);
        return ResponseEntity.ok(FacilityBranch_ResponseDto.toDTO(updated));
    }

    // Get Facility by ID
    @Operation(summary = "Get a facility by ID")
    @GetMapping("/{branchId}")
    public ResponseEntity<FacilityBranch_DTO> getFacilityBranch_ById(@PathVariable Integer branchId) {
        FacilityBranch facility = facilityBranchCrudService.getFacilityBranch_ById(branchId);
        return ResponseEntity.ok(FacilityBranch_ResponseDto.toDTO(facility));
    }

    // Get All Facilities (with pagination)
    @Operation(summary = "Get all facilities")
    @GetMapping
    public ResponseEntity<PageResponse<FacilityBranch_DTO>> getAllFacilityBranches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "branchId") String sortBy,
            @RequestParam(defaultValue = "ASC") String direction) {

        Page<FacilityBranch> facilitiesPage = facilityBranchCrudService.getAllFacilityBranches(page, size,sortBy,direction);

        var response = new PageResponse<>(
                facilitiesPage.getContent().stream()
                        .map(FacilityBranch_ResponseDto::toDTO)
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
    public ResponseEntity<PageResponse<FacilityBranch_DTO>> searchFacilityBranches(@RequestBody FacilityBranch_SearchRequest request) {
        var result = facilityBranchService.searchFacilityBranch(request);

        var response = new PageResponse<>(
                result.getContent().stream().map(FacilityBranch_ResponseDto::toDTO).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/{facilityId}/branches")
    public ResponseEntity<List<FacilityBranchResponse>> getBranches(
            @PathVariable Integer facilityId
    ) {
        return ResponseEntity.ok(branchService.getBranchesByFacility(facilityId));
    }


}
