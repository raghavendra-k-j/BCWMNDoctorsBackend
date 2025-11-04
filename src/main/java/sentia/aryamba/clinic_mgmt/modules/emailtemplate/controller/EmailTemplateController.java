package sentia.aryamba.clinic_mgmt.modules.emailtemplate.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.pagination.PageResponse;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.dto.EmailTemplateDTO;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.dto.EmailTemplateResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.dto.EmailTemplateSpecification;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity.EmailTemplate;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.service.interfaces.EmailTemplateCURDService;
import sentia.aryamba.clinic_mgmt.modules.emailtemplate.service.interfaces.EmailTemplateService;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilityDTO;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilityResponseDto;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientDTO;
import sentia.aryamba.clinic_mgmt.modules.patient.dto.PatientResponseDto;
import sentia.aryamba.clinic_mgmt.modules.patient.entity.Patient;

import java.util.List;

@RestController
@RequestMapping("/emailtemplate")
@Tag(name = "Email Template", description = "Operations for creating email template")
public class EmailTemplateController {

    private final EmailTemplateCURDService emailTemplateCURDService;
    private final EmailTemplateService emailTemplateService;


    @Autowired
    public EmailTemplateController(EmailTemplateCURDService emailTemplateCURDService, EmailTemplateService emailTemplateService) {
        this.emailTemplateCURDService = emailTemplateCURDService;
        this.emailTemplateService = emailTemplateService;
    }

    //  Create email template
    @Operation(summary = "Create a new email template")
    @PostMapping
    public ResponseEntity<EmailTemplateDTO> createUserRole(@Valid @RequestBody EmailTemplateDTO userRoleDTO) {
        EmailTemplate emailTemplate = EmailTemplateResponseDTO.toEntity(userRoleDTO, true);
        EmailTemplate saved = emailTemplateCURDService.createEmailTemplate(emailTemplate);
        return ResponseEntity.ok(EmailTemplateResponseDTO.toDTO(saved));
    }

    // Update email template
    @Operation(summary = "Update email template by emailTempId")
    @PutMapping("/{emailTempId}")
    public ResponseEntity<EmailTemplateDTO> updateEmailTemplate(
            @PathVariable Integer emailTempId,
            @Valid @RequestBody EmailTemplateDTO userRoleDTO) {
        EmailTemplate emailTemplate = EmailTemplateResponseDTO.toEntity(userRoleDTO, false);
        emailTemplate.setEmailTempId(emailTempId); // set manually from URL
        EmailTemplate updated = emailTemplateCURDService.updateEmailTemplate(emailTempId, emailTemplate);
        return ResponseEntity.ok(EmailTemplateResponseDTO.toDTO(updated));
    }

    // Get Facility by ID
    @Operation(summary = "Get email template ID")
    @GetMapping("/{emailTempId}")
    public ResponseEntity<EmailTemplateDTO> getEmailTemplateById(@PathVariable Integer emailTempId) {
        EmailTemplate emailTemplate = emailTemplateCURDService.getEmailTemplateById(emailTempId);
        return ResponseEntity.ok(EmailTemplateResponseDTO.toDTO(emailTemplate));
    }


    @GetMapping
    @Operation(summary = "Get all email templates (with pagination , sorting filters and search)")
    public ResponseEntity<PageResponse<EmailTemplateDTO>> getAllEmailTemplates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "email_temp_id,desc") List<String> sort, // <-- NEW
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String useCase,
            @RequestParam(required = false) String status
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

        Page<EmailTemplate> facilitiesPage = emailTemplateCURDService.getAllEmailTemplates(pageable,search,useCase,status);

        var response = new PageResponse<>(
                facilitiesPage.getContent().stream()
                        .map(EmailTemplateResponseDTO::toDTO)
                        .toList(),
                facilitiesPage.getNumber(),
                facilitiesPage.getSize(),
                facilitiesPage.getTotalElements(),
                facilitiesPage.getTotalPages(),
                facilitiesPage.isLast()
        );

//        Specification<EmailTemplate> spec = Specification
//                .where(EmailTemplateSpecification.hasEmailSubLike(useCase)).and(EmailTemplateSpecification.hasSearch(search));
//                .and(FacilitySpecification.hasType(type))
//                .and(FacilitySpecification.isActive(active)


        return ResponseEntity.ok(response);
    }

}
