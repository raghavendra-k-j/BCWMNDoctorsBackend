/*
package sentia.aryamba.clinic_mgmt.modules.patient.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientDTO;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientResponseDto;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;
import sentia.aryamba.clinic_mgmt.modules.patient.models.PatientRegDetails;
import sentia.aryamba.clinic_mgmt.modules.patient.models.UpsertPatientRegReq;
import sentia.aryamba.clinic_mgmt.modules.patient.service.PatientUpsertService;
import sentia.aryamba.clinic_mgmt.modules.patient.service.interfaces.PatientCURDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentStaffService;

import java.util.List;


@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {


    private final PatientCURDService patientCRUDService;
    private final CurrentStaffService currentStaffService;
//    private final PatientQueryServices roleQueryService;
    private final PatientUpsertService roleUpsertService;

   */
/* @Autowired
    public PatientController(PatientCURDService patientCRUDService, FacilityService facilityService) {
        this.patientCRUDService = patientCRUDService;
//        this.facilityService = facilityService;
    }*//*


    // Create a new patient
    @Operation(summary = "Create a new patient")
    @PostMapping
    public ResponseEntity<PatientDTO> createPatient(@RequestBody PatientDTO request) {

        Patient patient = PatientResponseDto.toEntity(request, true);
        patient.setId(0L); // Ensure it's  null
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
    @PutMapping("deactivate/{womanId}/{inactivatedReason}")
    public ResponseEntity<PatientDTO> updateIfDeleted(
            @PathVariable String womanId,
    @PathVariable String inactivatedReason) {
        Patient updated = patientCRUDService.updateIfDeleted(womanId,inactivatedReason);
        return ResponseEntity.ok(PatientResponseDto.toDTO(updated));
    }

    // Get a patient by ID
    @Operation(summary = "Get a patient by ID")
    @GetMapping("/{autoId}")
    public ResponseEntity<PatientDTO> getPatientById(@PathVariable Long autoId) {
        Patient facility = patientCRUDService.getPatientById(autoId);
        return ResponseEntity.ok(PatientResponseDto.toDTO(facility));
    }

   */
/* // Update an existing role
    @PostMapping("/{woman_id}/update")
    public ResponseEntity<PatientRegDetails> update(HttpServletRequest request, @PathVariable("woman_id") String woman_id, @RequestBody UpsertPatientRegReq req) {
        CurrentStaff staff = currentStaffService.requireFromRequest(request);
        req.setWoman_id(woman_id);
        PatientRegDetails res = roleUpsertService.updatePatient(staff, req);
        return ResponseEntity.ok(res);
    }*//*


}
*/
