package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationType;

@Component
public class NotificationMessageFactoryBuilder {

    public NotificationMessageBuilder createMessageBuilder(NotificationType notificationType) {

        switch (notificationType) {
            case REGISTRATION:
                return new PatientRegistrationMessageBuilder("1189067222580551");

            default:
                throw new IllegalArgumentException(notificationType.name() + " is not implemented yet");
        }
    }
}

