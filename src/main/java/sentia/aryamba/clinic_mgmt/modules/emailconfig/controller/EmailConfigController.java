package sentia.aryamba.clinic_mgmt.modules.emailconfig.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sentia.aryamba.clinic_mgmt.modules.emailconfig.dto.EmailConfigDTO;
import sentia.aryamba.clinic_mgmt.modules.emailconfig.dto.EmailConfigResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.emailconfig.entity.EmailConfig;
import sentia.aryamba.clinic_mgmt.modules.emailconfig.service.interfaces.EmailConfigCURDService;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleResponseDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

@RestController
@RequestMapping("/emailconfig")
@Tag(name = "Email Config", description = "Operations for Email configuration")
public class EmailConfigController {

    EmailConfigCURDService emailConfigCURDService;

    EmailConfigController(EmailConfigCURDService emailConfigCURDService)
    {
      this.emailConfigCURDService = emailConfigCURDService;
    }

    //  Create User Role
    @Operation(summary = "Create a new email config")
    @PostMapping
    public ResponseEntity<EmailConfigDTO> createEmailConfig(@Valid @RequestBody EmailConfigDTO emailConfigDTO) {
        EmailConfig emailConfig = EmailConfigResponseDTO.toEntity(emailConfigDTO, true);
        EmailConfig saved = emailConfigCURDService.createEmailConfig(emailConfig);
        return ResponseEntity.ok(EmailConfigResponseDTO.toDTO(saved));
    }
}
