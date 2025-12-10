package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder;

import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationType;

@Component
public class NotificationMessageFactoryBuilder {

    public NotificationMessageBuilder createMessageBuilder(NotificationType notificationType) {

        switch (notificationType) {
            case REGISTRATION:
                final String templateName = "patient_registration_sucess_test"; // This should match with value in the MTalkZ Portal Message Templates
                return new PatientRegistrationMessageBuilder(templateName);

            default:
                throw new IllegalArgumentException(notificationType.name() + " is not implemented yet");
        }
    }
}

