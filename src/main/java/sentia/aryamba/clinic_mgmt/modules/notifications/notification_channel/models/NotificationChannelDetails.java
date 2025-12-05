package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDateTime;

@Setter
@Getter
public class NotificationChannelDetails {

    private Integer id;
    private Long branchId;
    private String notifCode;
    private String notifName;

    private String notifDescription;

    private Boolean smsEnabled;

    private Boolean emailEnabled;

    private Boolean whatsAppEnabled;

    private Boolean inAppEnabled;


    // Status
    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    // Audit Info
    private LocalDateTime createdAt;
    private StaffActor creator;
    private LocalDateTime updatedAt;
    private StaffActor updater;
}
