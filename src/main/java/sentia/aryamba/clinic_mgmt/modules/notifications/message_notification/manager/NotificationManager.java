package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.manager;

import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode.NotificationMode;

import java.util.List;

public class NotificationManager {

    private final List<NotificationMode> channels;

    public NotificationManager(List<NotificationMode> channels) {
        this.channels = channels;
    }

    public void notifyUser() {
        for (NotificationMode channel : channels) {
            channel.send();
        }
    }
}