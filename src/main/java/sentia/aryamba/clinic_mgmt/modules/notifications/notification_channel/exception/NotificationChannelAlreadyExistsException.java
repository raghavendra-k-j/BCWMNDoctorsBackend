package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.exception;

public class NotificationChannelAlreadyExistsException extends RuntimeException{
    public NotificationChannelAlreadyExistsException(String message) {
        super(message);
    }
}
