/*
package sentia.aryamba.clinic_mgmt.modules.doctor_availability.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.dto.DoctorAvailabilityDTO;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.service.DoctorAvailabilityService;

@RestController
@RequestMapping("/api/doctor-availability")
@RequiredArgsConstructor
public class DoctorAvailabilityController {

    private final DoctorAvailabilityService service;

    @PostMapping
    @Operation(summary = "Create new Doctor Availability record")
    public DoctorAvailabilityDTO create(@RequestBody DoctorAvailabilityDTO dto) {
        return service.createDoctorAvailability(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update Doctor Availability record by ID")
    public DoctorAvailabilityDTO update(@PathVariable("id") Integer id, @RequestBody DoctorAvailabilityDTO dto) {
        return service.updateDoctorAvailability(id, dto);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Doctor Availability record by ID")
    public DoctorAvailabilityDTO getById(@PathVariable("id") Integer id) {
        return service.getDoctorAvailabilityById(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete Doctor Availability record by ID")
    public void delete(@PathVariable("id") Integer id) {
        service.deleteDoctorAvailability(id);
    }

    @GetMapping("/search")
    @Operation(summary = "Search Doctor Availability with filters, pagination, and sorting")
    public Page<DoctorAvailabilityDTO> search(
            @RequestParam(required = false) String doctorId,
            @RequestParam(required = false) String dayOfWeek,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return service.searchDoctorAvailability(doctorId, dayOfWeek, isActive, PageRequest.of(page, size));
    }
}
*/
