package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import java.time.LocalDateTime;

@Entity
@Table(name = DBConstants.NotificationChannelDBConstants.TABLE_NAME)
@Getter
@Setter
public class NotificationChannel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.NotificationChannelDBConstants.ID)
    private Integer id;

    @Column(name = DBConstants.NotificationChannelDBConstants.FACILITY_ID)
    private Integer facilityId;

    @Column(name = DBConstants.NotificationChannelDBConstants.CODE, nullable = false, unique = true)
    private String notifCode;

    @Column(name = DBConstants.NotificationChannelDBConstants.NAME, nullable = false)
    private String notifName;

    @Column(name = DBConstants.NotificationChannelDBConstants.DESCRIPTION)
    private String notifDescription;

    @Column(name = DBConstants.NotificationChannelDBConstants.SMS_ENABLED)
    private Boolean notifSmsEnabled  = true;

    @Column(name = DBConstants.NotificationChannelDBConstants.WHATSAPP_ENABLED)
    private Boolean notifWhatsappEnabled = true;

    @Column(name = DBConstants.NotificationChannelDBConstants.EMAIL_ENABLED)
    private Boolean notifEmailEnabled  = true;

    @Column(name = DBConstants.NotificationChannelDBConstants.INAPP_ENABLED)
    private Boolean notifInappEnabled  = true;

    @Column(name = DBConstants.NotificationChannelDBConstants.IS_ACTIVE)
    private Boolean isActive = true;

    @Column(name = DBConstants.NotificationChannelDBConstants.INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = DBConstants.NotificationChannelDBConstants.CREATED_BY, nullable = false)
    private String createdBy;

    @Column(name = DBConstants.NotificationChannelDBConstants.CREATED_DATE, nullable = false)
    private LocalDateTime createdDate;

    @Column(name = DBConstants.NotificationChannelDBConstants.UPDATED_BY)
    private String updatedBy;

    @Column(name = DBConstants.NotificationChannelDBConstants.UPDATED_DATE)
    private LocalDateTime updatedDate;
}
