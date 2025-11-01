package sentia.aryamba.clinic_mgmt.modules.patient.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilityDTO;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilityResponseDto;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.facility.service.interfaces.FacilityService;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientDTO;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientResponseDto;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patient.service.interfaces.PatientCURDService;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

import java.util.List;

@RestController
@RequestMapping("/patients")
public class PatientController {


    private final PatientCURDService patientCRUDService;

    @Autowired
    public PatientController(PatientCURDService patientCRUDService, FacilityService facilityService) {
        this.patientCRUDService = patientCRUDService;
//        this.facilityService = facilityService;
    }

    // Create a new patient
    @Operation(summary = "Create a new patient")
    @PostMapping
    public ResponseEntity<PatientDTO> createPatient(@RequestBody PatientDTO request) {

        Patient patient = PatientResponseDto.toEntity(request, true);
        patient.setAutoId(0); // Ensure it's  null
        Patient saved = patientCRUDService.createPatient(patient);
        return ResponseEntity.ok(PatientResponseDto.toDTO(saved));
    }

    @GetMapping
    @Operation(summary = "Get all patients (with pagination , sorting and search)")
    public ResponseEntity<PageResponse<PatientDTO>> getAllPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "auto_id,desc") List<String> sort, // <-- NEW
            @RequestParam(required = false) String search
    ) {
        // Build Sort object from request
        Sort sortObj = Sort.by(
                sort.stream()
                        .map(order -> {
                            String[] parts = order.split(",");
                            String field = parts[0];
                            Sort.Direction direction = (parts.length > 1 && parts[1].equalsIgnoreCase("desc"))
                                    ? Sort.Direction.DESC
                                    : Sort.Direction.ASC;
                            return new Sort.Order(direction, field);
                        })
                        .toList()
        );

        Pageable pageable = PageRequest.of(page, size, sortObj);

        Page<Patient> facilitiesPage = patientCRUDService.getAllPatients(pageable,search);

        var response = new PageResponse<>(
                facilitiesPage.getContent().stream()
                        .map(PatientResponseDto::toDTO)
                        .toList(),
                facilitiesPage.getNumber(),
                facilitiesPage.getSize(),
                facilitiesPage.getTotalElements(),
                facilitiesPage.getTotalPages(),
                facilitiesPage.isLast()
        );

        return ResponseEntity.ok(response);
    }

    // Update Facility
    @Operation(summary = "Update womanIsactive,inactivatedAt,inactivatedReason by womanId")
    @PutMapping("deactivate/{womanId}")
    public ResponseEntity<PatientDTO> updateIfDeleted(
            @PathVariable String womanId,
            @Valid @RequestBody PatientDTO userRoleDTO,
    @PathVariable String inactivatedReason) {
        Patient patient = PatientResponseDto.toEntity(userRoleDTO, false);
        patient.setWomanId(womanId); // set manually from URL
        Patient updated = patientCRUDService.updateIfDeleted(womanId,inactivatedReason, patient);
        return ResponseEntity.ok(PatientResponseDto.toDTO(updated));
    }


    /*// Get all patients
    @GetMapping
    public List<PatientResponseDto> getAllPatients() {
        return patientService.getAllPatients();
    }

    // Get a patient by ID
    @GetMapping("/{id}")
    public PatientResponseDto getPatientById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    // Update a patient
    @PutMapping("/{id}")
    public PatientResponseDto updatePatient(@PathVariable Long id, @RequestBody PatientRequestDto request) {
        return patientService.updatePatient(id, request);
    }

    // Delete a patient
    @DeleteMapping("/{id}")
    public void deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
    }*/
}
