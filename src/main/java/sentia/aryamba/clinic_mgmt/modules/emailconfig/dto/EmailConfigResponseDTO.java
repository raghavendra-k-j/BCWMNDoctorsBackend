package sentia.aryamba.clinic_mgmt.modules.emailconfig.dto;

import sentia.aryamba.clinic_mgmt.modules.emailconfig.entity.EmailConfig;
import sentia.aryamba.clinic_mgmt.modules.user_role.dto.UserRoleDTO;
import sentia.aryamba.clinic_mgmt.modules.user_role.entity.UserRole;

public class EmailConfigResponseDTO {

    // Entity → DTO
    public static EmailConfigDTO toDTO(EmailConfig emailConfig) {
        if (emailConfig == null) return null;

        EmailConfigDTO dto = new EmailConfigDTO();
        dto.setId(emailConfig.getId());
        dto.setFacility_id(emailConfig.getFacility_Id());
        dto.setHost(emailConfig.getHost());
        dto.setPort(emailConfig.getPort());
        dto.setUsername(emailConfig.getUserName());
        dto.setPassword(emailConfig.getPassword());
        dto.setFrom_email(emailConfig.getFromEmail());
        dto.setDisplay_name(emailConfig.getDisplayName());
        dto.setEncryption_type(emailConfig.getEncryptionType());
        dto.setCreated_by(emailConfig.getCreatedBy());
        dto.setCreated_date(emailConfig.getCreatedDate());
        dto.setUpdated_by(emailConfig.getUpdatedBy());
        dto.setUpdated_date(emailConfig.getUpdatedDate());

        return dto;
    }


    // DTO → Entity
    public static EmailConfig toEntity(EmailConfigDTO dto, boolean isCreate) {
        if (dto == null) return null;

        EmailConfig emailConfig = new EmailConfig();

        // Only set ID if it's NOT a create operation
        if (!isCreate) {
            emailConfig.setId(dto.getId());
        }else
            emailConfig.setId(null);
        emailConfig.setFacility_Id(dto.getFacility_id());
        emailConfig.setHost(dto.getHost());
        emailConfig.setPort(dto.getPort());
        emailConfig.setUserName(dto.getUsername());
        emailConfig.setPassword(dto.getPassword());
        emailConfig.setFromEmail(dto.getFrom_email());
        emailConfig.setDisplayName(dto.getDisplay_name());
        emailConfig.setEncryptionType(dto.getEncryption_type());
        emailConfig.setCreatedBy(dto.getCreated_by());
        emailConfig.setCreatedDate(dto.getCreated_date());
        emailConfig.setUpdatedBy(dto.getUpdated_by());
        emailConfig.setUpdatedDate(dto.getUpdated_date());


        return emailConfig;
    }

}
