package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service;

import org.springframework.data.domain.Page;
import sentia.aryamba.clinic_mgmt.modules.facility.dto.FacilitySearchRequest;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelDTO;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.dto.NotificationChannelSearchRequest;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;

import java.util.Map;

public interface NotificationChannelService {
    NotificationChannelDTO createNotificationChannel(NotificationChannelDTO dto);

    NotificationChannelDTO updateNotificationChannel(String id, NotificationChannelDTO dto);

    NotificationChannelDTO getNotificationChannelById(String id);

    void deleteNotificationChannel(String id);

    Page<NotificationChannel> searchNotificationChannels(NotificationChannelSearchRequest request);

    NotificationChannelDTO getNotificationChannelByName(String ntcm_name);

}
