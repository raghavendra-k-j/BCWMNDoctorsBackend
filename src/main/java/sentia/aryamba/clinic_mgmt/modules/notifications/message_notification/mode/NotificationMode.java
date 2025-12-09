package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode;

import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.MessageTemplateData;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.NotificationMessageBuilder;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerService;

public abstract class NotificationMode {

    protected final NotificationMessageBuilder messageBuilder;
    protected final MessageTemplateData entity;
    protected final String phoneNumber;
    protected final MessengerService messengerService;

    protected NotificationMode(
            NotificationMessageBuilder messageBuilder,
            MessageTemplateData entity,
            String phoneNumber,
            MessengerService messengerService
    ) {
        this.messageBuilder = messageBuilder;
        this.entity = entity;
        this.phoneNumber = phoneNumber;
        this.messengerService = messengerService;
    }

    public abstract void send();
}

