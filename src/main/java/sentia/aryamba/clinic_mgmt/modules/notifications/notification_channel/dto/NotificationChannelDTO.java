package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class NotificationChannelDTO {

    private Integer id;
    private Integer facilityId;
    private String notifCode;
    private String notifName;
    private String notifDescription;
    private Boolean notifSmsEnabled;
    private Boolean notifWhatsappEnabled;
    private Boolean notifEmailEnabled;
    private Boolean notifInappEnabled;
    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String createdBy;
    private LocalDateTime createdDate;
    private String updatedBy;
    private LocalDateTime updatedDate;
}