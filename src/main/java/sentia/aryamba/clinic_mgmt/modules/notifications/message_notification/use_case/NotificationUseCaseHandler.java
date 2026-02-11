package sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case;

import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service.NotificationChannelService;

import java.util.List;

// Class to Fetch the NotificationChannelMaster row from DB, based on the NotificationUseCase.
@Component
public class NotificationUseCaseHandler {

    private final NotificationChannelService notificationChannelService;

    public NotificationUseCaseHandler(NotificationChannelService notificationChannelService) {this.notificationChannelService = notificationChannelService;}

    public NotificationChannelDTO fetchUseCaseDetailsByUseCase(NotificationUseCase useCase) {

        return notificationChannelService.getNotificationChannelByName(useCase.name());

    }

    public List<NotificationChannelDTO> fetchAllUseCase(){
        return  notificationChannelService.fetchAllUseCase();
    }
}
