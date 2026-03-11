package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import sentia.aryamba.clinic_mgmt.constants.DBConstants;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditTrackable;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditUtils;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditValue;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = DBConstants.NotificationChannelDBConstants.TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class NotificationChannel  implements AuditTrackable<NotificationChannel>, Cloneable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = DBConstants.NotificationChannelDBConstants.ID)
    private Integer notificationChannelId;

    @Column(name = DBConstants.NotificationChannelDBConstants.BRANCH_ID)
    private Long branchId;

    @Column(name = DBConstants.NotificationChannelDBConstants.CODE, nullable = false, unique = true)
    private String notifCode;

    @Column(name = DBConstants.NotificationChannelDBConstants.NAME, nullable = false)
    private String notifName;

    @Column(name = DBConstants.NotificationChannelDBConstants.DESCRIPTION)
    private String notifDescription;

    @Column(name = DBConstants.NotificationChannelDBConstants.SMS_ENABLED)
    private Boolean notifSmsEnabled  = true;

    @Column(name = DBConstants.NotificationChannelDBConstants.SMS_TEMPLATE_NAME)
    private String notifSmsTemplateName;

    @Column(name = DBConstants.NotificationChannelDBConstants.SMS_TEMPLATE_ID)
    private String notifSmsTemplateId;

    @Column(name = DBConstants.NotificationChannelDBConstants.WHATSAPP_ENABLED)
    private Boolean notifWhatsappEnabled = true;

    @Column(name = DBConstants.NotificationChannelDBConstants.WHATSAPP_TEMPLATE_NAME)
    private String notifWhatsappTemplateName;

    @Column(name = DBConstants.NotificationChannelDBConstants.WHATSAPP_TEMPLATE_ID)
    private String notifWhatsappTemplateId;

    @Column(name = DBConstants.NotificationChannelDBConstants.TEMPLATE_PARAMS_PATH)
    private String notifTemplateParamsPath;

    @Column(name = DBConstants.NotificationChannelDBConstants.EMAIL_ENABLED)
    private Boolean notifEmailEnabled  = true;

    @Column(name = DBConstants.NotificationChannelDBConstants.EMAIL_TEMPLATE_ID)
    private String notifEmailTemplateId;

    @Column(name = DBConstants.NotificationChannelDBConstants.INAPP_ENABLED)
    private Boolean notifInappEnabled = true;

    @Column(name = DBConstants.DeactivatableColumns.IS_ACTIVE)
    private Boolean isActive = true;

    @Column(name = DBConstants.DeactivatableColumns.INACTIVATED_AT)
    private LocalDateTime inactivatedAt;

    @Column(name = DBConstants.DeactivatableColumns.INACTIVE_REASON)
    private String inActivatedReason;

    @Column(name = DBConstants.BasicDateColumns.CREATED_BY, nullable = false)
    private Long createdBy;

    @Column(name = DBConstants.BasicDateColumns.CREATED_DATE, nullable = false)
    private LocalDateTime createdDate;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_BY)
    private Long updatedBy;

    @Column(name = DBConstants.BasicDateColumns.UPDATED_DATE)
    private LocalDateTime updatedDate;

    @Override
    public List<AuditValue> getAuditData(NotificationChannel oldEntity) {
        return AuditUtils.compareEntities(oldEntity, this);

    }

    @Override
    public List<AuditValue> getDeleteAuditData() {
        return AuditUtils.getDeleteAuditData(this);

    }

    @Override
    public String getAuditRecordId() {
        return notificationChannelId.toString();

    }

    @Override
    public String getTableName() {
        return DBConstants.NotificationChannelDBConstants.TABLE_NAME;
    }

    @Override
    public NotificationChannel clone() {
        try {
            return (NotificationChannel) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Clone not supported", e);
        }
    }
}
