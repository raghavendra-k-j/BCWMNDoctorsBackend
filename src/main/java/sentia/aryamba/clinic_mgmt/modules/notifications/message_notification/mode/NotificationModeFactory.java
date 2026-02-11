package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config.SmsMessengerConfig;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.config.WaMessengerConfig;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerParams;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.NotificationAuditLogger;

@Component
@RequiredArgsConstructor
public class NotificationModeFactory {

    public final NotificationAuditLogger notificationAuditLogger;
    private final WaMessengerConfig waMessengerConfig;
    private final SmsMessengerConfig smsMessengerConfig;

    public WhatsappMode createWhatsapp(MessengerParams params) {
        return new WhatsappMode(params, waMessengerConfig, notificationAuditLogger);
    }

    public SMSMode createSms(MessengerParams params) {
        return new SMSMode(params, smsMessengerConfig, notificationAuditLogger);
    }
}

