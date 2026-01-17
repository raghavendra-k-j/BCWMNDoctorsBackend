package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class NotificationChannelDTO {

    private Integer id;
    private Long branchId;
    private String notifCode;
    private String notifName;
    private String notifDescription;
    private Boolean notifSmsEnabled;
    private Boolean notifWhatsappEnabled;
    private Boolean notifEmailEnabled;
    private Boolean notifInappEnabled;
    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private Long createdBy;
    private LocalDateTime createdDate;
    private Long updatedBy;
    private LocalDateTime updatedDate;
    private String waTemplateId;
    private String waTemplateName;
    private String smsTemplateId;
    private String smsTemplateName;
    private String templateParamsPath;
}