package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode;

import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.service.MessengerParams;

// Base Class for Any type of Platform Ex: Whatsapp, SMS to Integrate the API calls
public abstract class NotificationMode {
    protected final MessengerParams messengerParams;

    protected NotificationMode(MessengerParams messengerParams) {
        this.messengerParams = messengerParams;
    }

    public abstract void send();
}

