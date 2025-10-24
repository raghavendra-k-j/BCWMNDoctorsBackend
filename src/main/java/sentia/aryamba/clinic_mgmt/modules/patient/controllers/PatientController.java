package sentia.aryamba.clinic_mgmt.modules.patient.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientRequestDto;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientResponseDto;
import sentia.aryamba.clinic_mgmt.modules.patient.service.PatientService;

@RestController
@RequestMapping("/patients")
public class PatientController {

    @Autowired
    private PatientService patientService;

    // Create a new patient
    @PostMapping
    public PatientResponseDto createPatient(@RequestBody PatientRequestDto request) {
        System.out.println(request.getFirstName());
        return patientService.createPatient(request);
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
