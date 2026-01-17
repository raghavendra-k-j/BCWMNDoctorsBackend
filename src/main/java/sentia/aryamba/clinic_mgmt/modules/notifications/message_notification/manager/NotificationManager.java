package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.manager;

import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.mode.NotificationMode;

import java.util.List;

// Manages and triggers notifications across multiple enabled channels
@Slf4j
public class NotificationManager {

    private final List<NotificationMode> channels;

    public NotificationManager(List<NotificationMode> channels) {
        this.channels = channels;
    }

    // Sends notifications through all configured channels
    // Right Place to Handle the Notification Triggering event for all Platforms
    public void notifyUser() {
        if (channels.isEmpty()) {
            log.info("No Platform was enabled for the Notification");
            return;
        }
        for (NotificationMode channel : channels) {
            channel.send();
        }
    }
}