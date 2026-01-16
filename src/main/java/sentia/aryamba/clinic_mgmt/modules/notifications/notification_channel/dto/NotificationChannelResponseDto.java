package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto;

import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;

import java.time.LocalDateTime;

public class NotificationChannelResponseDto {

    // Entity → DTO
    public static NotificationChannelDTO toDTO(NotificationChannel entity) {
        if (entity == null) return null;

        NotificationChannelDTO dto = new NotificationChannelDTO();
        dto.setId(entity.getNotificationChannelId());
        dto.setBranchId(entity.getBranchId());
        dto.setNotifCode(entity.getNotifCode());
        dto.setNotifName(entity.getNotifName());
        dto.setNotifDescription(entity.getNotifDescription());
        dto.setNotifSmsEnabled(entity.getNotifSmsEnabled());
        dto.setNotifWhatsappEnabled(entity.getNotifWhatsappEnabled());
        dto.setNotifEmailEnabled(entity.getNotifEmailEnabled());
        dto.setNotifInappEnabled(entity.getNotifInappEnabled());
        dto.setIsActive(entity.getIsActive());
        dto.setInactivatedAt(entity.getInactivatedAt());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedDate(entity.getCreatedDate());
        dto.setUpdatedBy(entity.getUpdatedBy());
        dto.setUpdatedDate(entity.getUpdatedDate());
        dto.setWaTemplateName(entity.getNotifWhatsappTemplateName());
        dto.setWaTemplateId(entity.getNotifWhatsappTemplateId());
        dto.setSmsTemplateName(entity.getNotifSmsTemplateName());
        dto.setSmsTemplateId(entity.getNotifSmsTemplateId());
        dto.setTemplateParamsPath(entity.getNotifTemplateParamsPath());
        return dto;
    }

    // DTO → Entity
    public static NotificationChannel toEntity(NotificationChannelDTO dto, boolean isCreate) {
        if (dto == null) return null;

        NotificationChannel entity = new NotificationChannel();
//        if (!isCreate) entity.setNotificationChannelId(dto.getId());

        entity.setBranchId(dto.getBranchId());
        entity.setNotifCode(dto.getNotifCode());
        entity.setNotifName(dto.getNotifName());
        entity.setNotifDescription(dto.getNotifDescription());
        entity.setNotifSmsEnabled(dto.getNotifSmsEnabled());
        entity.setNotifWhatsappEnabled(dto.getNotifWhatsappEnabled());
        entity.setNotifEmailEnabled(dto.getNotifEmailEnabled());
        entity.setNotifInappEnabled(dto.getNotifInappEnabled());
        entity.setIsActive(dto.getIsActive());
        entity.setInactivatedAt(dto.getInactivatedAt());
        entity.setCreatedBy(dto.getCreatedBy());
        entity.setCreatedDate(dto.getCreatedDate() != null ? dto.getCreatedDate() : LocalDateTime.now());
        entity.setUpdatedBy(dto.getUpdatedBy());
        entity.setUpdatedDate(dto.getUpdatedDate() != null ? dto.getUpdatedDate() : LocalDateTime.now());

        return entity;
    }
}