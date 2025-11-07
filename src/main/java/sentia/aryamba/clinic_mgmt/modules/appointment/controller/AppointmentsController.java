package sentia.aryamba.clinic_mgmt.modules.appointment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.appointment.dto.AppointentsResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.appointment.dto.AppointmentsDTO;
import sentia.aryamba.clinic_mgmt.modules.appointment.entity.Appointments;
import sentia.aryamba.clinic_mgmt.modules.appointment.service.interfaces.AppointmentsCURDService;
import sentia.aryamba.clinic_mgmt.modules.appointment.service.interfaces.AppointmentsService;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.dto.EmailTemplateDTO;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.dto.EmailTemplateResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity.EmailTemplate;

import java.util.List;

@RestController
@RequestMapping("/appointments")
@Tag(name = "Appointment", description = "Operations for managing appointments")
public class AppointmentsController {

    private final AppointmentsCURDService appointmentsCURDService;
    private final AppointmentsService appointmentsService;

    @Autowired
    public AppointmentsController(AppointmentsCURDService appointmentsCURDService, AppointmentsService appointmentsService) {
        this.appointmentsCURDService = appointmentsCURDService;
        this.appointmentsService = appointmentsService;
    }

    //  Create Facility
    @Operation(summary = "Create a new apointment")
    @PostMapping
    public ResponseEntity<AppointmentsDTO> createAppointment(@Valid @RequestBody AppointmentsDTO appointmentsDTO) {
        Appointments appointments = AppointentsResponseDTO.toEntity(appointmentsDTO, true);
        Appointments saved = appointmentsCURDService.createAppointment(appointments);
        return ResponseEntity.ok(AppointentsResponseDTO.toDTO(saved));
    }

    @GetMapping
    @Operation(summary = "Get all appointments  (with pagination , sorting, filters and search)")
    public ResponseEntity<PageResponse<AppointmentsDTO>> getAllAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appointment_id,desc") List<String> sort, // <-- NEW
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String paymentStatus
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

        Page<Appointments> appointmentPage = appointmentsCURDService.getAllAppointments(pageable,search,status,paymentStatus);

        var response = new PageResponse<>(
                appointmentPage.getContent().stream()
                        .map(AppointentsResponseDTO::toDTO)
                        .toList(),
                appointmentPage.getNumber(),
                appointmentPage.getSize(),
                appointmentPage.getTotalElements(),
                appointmentPage.getTotalPages(),
                appointmentPage.isLast()
        );

        return ResponseEntity.ok(response);
    }

    // Update email template
    @Operation(summary = "Update appointment status by appointmentId")
    @PutMapping("/{appointmentId}")
    public ResponseEntity<AppointmentsDTO> updateAppointmentStatus(
            @PathVariable Integer appointmentId,
            @Valid @RequestBody AppointmentsDTO appointmentDTO,
            @RequestParam String appointmentStatus) {
        Appointments appointments = AppointentsResponseDTO.toEntity(appointmentDTO, false);
        appointments.setAppointmentStatus(appointmentStatus);
        Appointments updated = appointmentsCURDService.updateAppointmentStatus(appointmentId, appointments);
        return ResponseEntity.ok(AppointentsResponseDTO.toDTO(updated));
    }

    @Operation(summary =  "Get appointment details by id")
    @PutMapping("/{appointmentId}/appointmentdetails")
    public ResponseEntity<AppointmentsDTO> getAppointmentDetailsById(@PathVariable Integer appointmentId)
    {
      Appointments appointments =   appointmentsCURDService.getAppointmentById(appointmentId);
      return ResponseEntity.ok(AppointentsResponseDTO.toDTO(appointments));
    }

    @Operation(summary =  "Get payment status by id")
    @PutMapping("/{appointmentId}/status")
    public String getPaymentStatusById(@PathVariable Integer appointmentId)
    {
        String paymentStatus =   appointmentsCURDService.getPaymentStatusById(appointmentId);
        return paymentStatus;
    }

}
