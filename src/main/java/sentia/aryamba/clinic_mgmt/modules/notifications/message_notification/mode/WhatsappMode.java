package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode;

import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.MessageTemplateData;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.NotificationMessageBuilder;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerService;

public class WhatsappMode extends NotificationMode {

    public WhatsappMode(
            NotificationMessageBuilder messageBuilder,
            MessageTemplateData entity,
            String phoneNumber,
            MessengerService messengerService
    ) {
        super(messageBuilder, entity, phoneNumber, messengerService);
    }

    @Override
    public void send() {
//        List<String> params = messageBuilder.buildMessage(entity);
        messengerService.sendWhatsapp();
    }
}

