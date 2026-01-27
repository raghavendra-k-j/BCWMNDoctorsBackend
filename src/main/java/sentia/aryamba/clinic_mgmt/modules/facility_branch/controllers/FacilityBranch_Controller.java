package sentia.aryamba.clinic_mgmt.modules.facility_branch.controllers;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.commons.models.DeactivateEntityReq;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.dto.*;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.entity.FacilityBranch;
import sentia.aryamba.clinic_mgmt.modules.facility_branch.service.*;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models.FacilityDetails;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityLogoService;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.services.MedicalHistoryMasterDataServie;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/facilitybranch")
@Tag(name = "Facility Branch Management", description = "Operations for managing facility Branch")
public class FacilityBranch_Controller {


    private final BranchService branchService;
    private final FacilityBranchLogoService facilityLogoService;
    private final CurrentActorService currentActorService;
    private final FacilityBranchUpsertService facilityBranchUpsertService;

/*
    @Autowired
    public FacilityBranch_Controller(FacilityBranch_CRUDService facilityBranchCrudService, FacilityBranch_Service facilityBranchService) {
        this.facilityBranchCrudService = facilityBranchCrudService;
        this.facilityBranchService = facilityBranchService;
    }*/

   /* //  Create Facility
    @Operation(summary = "Create a new facility")
    @PostMapping
    public ResponseEntity<FacilityBranch_DTO> createFacilityBranch(@Valid @RequestBody FacilityBranch_DTO facilityDTO) {
        // Don’t set facilityId here; DB will generate it
        FacilityBranch facilityBranch = FacilityBranch_ResponseDto.toEntity(facilityDTO, true);
        facilityBranch.setBranchId(null); // Ensure it's  null
        FacilityBranch saved = facilityBranchCrudService.createFacilityBranch(facilityBranch);
        return ResponseEntity.ok(FacilityBranch_ResponseDto.toDTO(saved));
    }*/

 /*   // Update Facility
    @Operation(summary = "Update a facility by ID")
    @PutMapping("/{branchId}")
    public ResponseEntity<FacilityBranch_DTO> updateFacilityBranch(
            @PathVariable Integer branchId,
            @Valid @RequestBody FacilityBranch_DTO facilityBranchDto) {
        FacilityBranch facilityBranch = FacilityBranch_ResponseDto.toEntity(facilityBranchDto, false);
        facilityBranch.setFacilityId(branchId); // set manually from URL
        FacilityBranch updated = facilityBranchCrudService.updateFacilityBranch(branchId, facilityBranch);
        return ResponseEntity.ok(FacilityBranch_ResponseDto.toDTO(updated));
    }*/

  /*  // Get Facility by ID
    @Operation(summary = "Get a facility by ID")
    @GetMapping("/{branchId}")
    public ResponseEntity<FacilityBranch_DTO> getFacilityBranch_ById(@PathVariable Integer branchId) {
        FacilityBranch facility = facilityBranchCrudService.getFacilityBranch_ById(branchId);
        return ResponseEntity.ok(FacilityBranch_ResponseDto.toDTO(facility));
    }*/

   /* // Get All Facilities (with pagination)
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
    }*/

  /*  // Dynamic Search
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
    }*/


    @GetMapping("/{facilityId}/branches")
    public ResponseEntity<List<FacilityBranchResponse>> getBranches(
            @PathVariable Long facilityId) {

        return ResponseEntity.ok(branchService.getBranchesByFacility(facilityId));

    }


    @PostMapping
    @Operation(summary = "Create Branch", description = "Create a new Branch")
    public ResponseEntity<FacilityBranchDetails> createFacilityBranch(HttpServletRequest request, @Valid @RequestBody FacilityBranchUpsertReq req) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        FacilityBranchDetails branchDetails = facilityBranchUpsertService.upsertFacilityBranch(actor, req);
        return ResponseEntity.ok(branchDetails);
    }

    // Update an existing branch
    @PostMapping("/{facilityId}/{branchId}/update")
    @Operation(summary = "Edit Branch", description = "Edit Branch")
    public ResponseEntity<FacilityBranchDetails> update(HttpServletRequest request, @PathVariable("facilityId") Long  facilityId,@PathVariable("branchId") Long branchId, @RequestBody FacilityBranchUpsertReq req) {
        CurrentStaff staff = currentActorService.requireStaffFromRequest(request);
        req.setFacilityId(facilityId);
        req.setBranchId(branchId);
        FacilityBranchDetails res = facilityBranchUpsertService.upsertFacilityBranch(staff, req);
        return ResponseEntity.ok(res);
    }


    @Operation(summary = "get facility branch by facility id with search")
    @PostMapping("/{facilityId}")
    public ResponseEntity<PageResponse<FacilityBranchDetails>> getFacilityBranch(
            HttpServletRequest httpRequest,
            @PathVariable Long facilityId,
            @RequestBody FacilityBranch_SearchRequest request
    ) {

        CurrentStaff actor = currentActorService.requireFromRequest(httpRequest);

        Page<FacilityBranch> page =
                branchService.searchReports(facilityId, request);

        PageResponse<FacilityBranchDetails> response =
                new PageResponse<>(
                        page.getContent()
                                .stream()
                                .map(FacilityBranchDetails::toDTO)
                                .toList(),
                        page.getNumber(),
                        page.getSize(),
                        page.getTotalElements(),
                        page.getTotalPages(),
                        page.isLast()
                );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{facilityId}/{branchId}/delete")
    @Operation(summary = "Delete Branch", description = "Delete a branch")
    public ResponseEntity<FacilityBranchDetails> deleteBranch(HttpServletRequest request, @PathVariable("facilityId") Long facilityId,
                                                                      @PathVariable("branchId") Long branchId, @Valid @RequestBody DeactivateEntityReq req
    ) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        var facilityBranchDetails = facilityBranchUpsertService.deleteBranch(actor, facilityId,branchId,req.getReason());
        return ResponseEntity.ok(facilityBranchDetails);
    }

    @Operation(summary = "get facility branch details by facility id and branch id")
    @GetMapping("/{facilityId}/{branchId}")
    public ResponseEntity<FacilityBranchDetails> getBranchDetail(HttpServletRequest request, @PathVariable Long facilityId, @PathVariable Long branchId) {
        CurrentStaff actor = currentActorService.requireFromRequest(request);
        FacilityBranchDetails completeVisitDetailsDTO =  branchService.getFacilityBranchDetailsById(actor,facilityId,branchId);
        return ResponseEntity.ok(completeVisitDetailsDTO);
    }

    @PostMapping("/{facilityId}/{branchId}/logo")
    @Operation(summary = "Update branch Logo")
    public ResponseEntity<FacilityBranchDetails> updateLogo(HttpServletRequest request, @PathVariable("facilityId") Long facilityId, @PathVariable("branchId") Long branchId, @RequestParam(value = "file", required = false) MultipartFile file) {
        CurrentStaff actor = currentActorService.requireStaffFromRequest(request);
        var updated = facilityLogoService.updateLogo(actor, facilityId,branchId, file);
        return ResponseEntity.ok(updated);
    }
}
