package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service;

import org.springframework.data.domain.Page;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;

import java.util.List;

public interface NotificationChannelService {
    NotificationChannelDTO createNotificationChannel(NotificationChannelDTO dto);

    NotificationChannelDTO updateNotificationChannel(String id, NotificationChannelDTO dto);

    NotificationChannelDTO getNotificationChannelById(String id);

    void deleteNotificationChannel(String id);

    Page<NotificationChannel> searchNotificationChannels(NotificationChannelSearchRequest request);

    NotificationChannelDTO getNotificationChannelByName(String ntcm_name);

    List<NotificationChannelDTO> fetchAllUseCase();
}
