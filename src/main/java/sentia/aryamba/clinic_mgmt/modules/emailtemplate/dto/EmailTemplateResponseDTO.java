package sentia.aryamba.clinic_mgmt.modules.emailtemplate.dto;

import sentia.aryamba.clinic_mgmt.modules.emailtemplate.entity.EmailTemplate;

public class EmailTemplateResponseDTO {

    // Entity → DTO
    public static EmailTemplateDTO toDTO(EmailTemplate emailTemplate) {
        if (emailTemplate == null) return null;

        EmailTemplateDTO dto = new EmailTemplateDTO();
        dto.setEmail_temp_id(emailTemplate.getEmailTempId());
        dto.setFacility_id(emailTemplate.getFacilityId());
        dto.setNotification_id(emailTemplate.getNotificationId());
        dto.setEmail_temp_subject(emailTemplate.getEmailTempSubject());
        dto.setEmail_temp_body_html(emailTemplate.getEmailTempBodyHtml());
        dto.setEmail_temp_placeholders(emailTemplate.getEmailTempPlaceholders());
        dto.setCreated_by(emailTemplate.getCreatedBy());
        dto.setCreated_date(emailTemplate.getCreatedDate());
        dto.setUpdated_by(emailTemplate.getUpdatedBy());
        dto.setUpdated_date(emailTemplate.getUpdatedDate());

        return dto;
    }

    // DTO → Entity
    public static EmailTemplate toEntity(EmailTemplateDTO dto, boolean isCreate) {
        if (dto == null) return null;

        EmailTemplate emailTemplate = new EmailTemplate();

        // Only set ID if it's NOT a create operation
        if (!isCreate) {
            emailTemplate.setEmailTempId(dto.getEmail_temp_id());
        }else
            emailTemplate.setEmailTempId(null);
        emailTemplate.setFacilityId(dto.getFacility_id());
        emailTemplate.setNotificationId(dto.getNotification_id());
        emailTemplate.setEmailTempSubject(dto.getEmail_temp_subject());
        emailTemplate.setEmailTempBodyHtml(dto.getEmail_temp_body_html());
        emailTemplate.setEmailTempPlaceholders(dto.getEmail_temp_placeholders());
        emailTemplate.setCreatedDate(dto.getCreated_date());
        emailTemplate.setCreatedBy(dto.getCreated_by());
        emailTemplate.setUpdatedBy(dto.getUpdated_by());
        emailTemplate.setUpdatedDate(dto.getUpdated_date());

        return emailTemplate;
    }

}
