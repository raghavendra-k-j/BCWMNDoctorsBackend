package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.context;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

@NoArgsConstructor
@Getter
@Setter
public class NotificationChannelUpsertContext {

    private boolean isUpdate;
    private CurrentStaff actor;
    private NotificationChannel existingNotificationChannel;
}
