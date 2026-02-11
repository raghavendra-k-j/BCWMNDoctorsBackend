package sentia.aryamba.clinic_mgmt.modules.messagingchannel.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.messagingchannel.constants.MessagingChannelConst;

/**
 * Entity for Messaging Channel Master table.
 * Stores configuration for SMS, WhatsApp, and Email notification channels.
 */
@Entity
@Table(name = MessagingChannelConst.TBL_MESSAGING_CHANNEL_MASTER)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MessagingChannelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = MessagingChannelConst.COL_MESSAGING_CHANNEL_ID)
    private Long messagingChannelId;

    // Identification
    @Column(name = MessagingChannelConst.COL_CHANNEL_CODE, unique = true, nullable = false, length = MessagingChannelConst.CHANNEL_CODE_MAX_LEN)
    private String channelCode;

    @Column(name = MessagingChannelConst.COL_CHANNEL_NAME, nullable = false, length = MessagingChannelConst.CHANNEL_NAME_MAX_LEN)
    private String channelName;

    @Column(name = MessagingChannelConst.COL_DESCRIPTION, columnDefinition = "TEXT")
    private String description;

    // SMS Configuration
    @Column(name = MessagingChannelConst.COL_SMS_ENABLED, nullable = false)
    private Boolean smsEnabled = false;

    @Column(name = MessagingChannelConst.COL_SMS_TEMPLATE_ID, length = MessagingChannelConst.TEMPLATE_ID_MAX_LEN)
    private String smsTemplateId;

    // WhatsApp Configuration
    @Column(name = MessagingChannelConst.COL_WHATSAPP_ENABLED, nullable = false)
    private Boolean whatsappEnabled = false;

    @Column(name = MessagingChannelConst.COL_WHATSAPP_TEMPLATE_NAME, length = MessagingChannelConst.TEMPLATE_NAME_MAX_LEN)
    private String whatsappTemplateName;

    // Email Configuration
    @Column(name = MessagingChannelConst.COL_EMAIL_ENABLED, nullable = false)
    private Boolean emailEnabled = false;

    @Column(name = MessagingChannelConst.COL_EMAIL_TEMPLATE_PATH, length = MessagingChannelConst.TEMPLATE_PATH_MAX_LEN)
    private String emailTemplatePath;

    // Template Parameters
    @Column(name = MessagingChannelConst.COL_TEMPLATE_PARAMS_PATH, length = MessagingChannelConst.TEMPLATE_PATH_MAX_LEN)
    private String templateParamsPath;
}
