package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler;

import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.manager.NotificationManager;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.MessageTemplateData;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.NotificationMessageBuilder;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.NotificationMessageFactoryBuilder;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode.NotificationMode;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode.WhatsappMode;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerService;

import java.util.ArrayList;
import java.util.List;

@Component
public class NotificationMessageHandler {
    final boolean isWhatsAppEnabled = true; // todo hardcoded for now, it should be fetched from the configuration

    public void triggerNotification(MessageTemplateData entity, NotificationType notificationType, String phoneNumber) {

        NotificationMessageBuilder messageBuilder = new NotificationMessageFactoryBuilder().createMessageBuilder(notificationType);

        List<NotificationMode> notificationModeList = new ArrayList<>();

        if (isWhatsAppEnabled) {
            MessengerService messengerService = new MessengerService(phoneNumber, messageBuilder.templateName, messageBuilder.buildMessage(entity));
            NotificationMode whatsappMode = new WhatsappMode(messageBuilder, entity, phoneNumber, messengerService);

            notificationModeList.add(whatsappMode);
        }

        NotificationManager manager = new NotificationManager(notificationModeList);

        manager.notifyUser();
    }
}

