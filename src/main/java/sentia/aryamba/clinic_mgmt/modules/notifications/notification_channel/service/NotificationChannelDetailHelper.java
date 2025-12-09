package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.models.NotificationChannelDetails;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.repository.NotificationChannelRepository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class NotificationChannelDetailHelper {

    private final StaffActorService staffActorService;
private final NotificationChannelRepository notificationChannelRepository;

    public NotificationChannelDetails buildNotificationChannelDetailsFromEntity(NotificationChannel entity) {
        if (entity == null) {
            return null;
        }
        NotificationChannelDetails details = new NotificationChannelDetails();

        // IDs
        details.setId(entity.getNotificationChannelId());
        details.setBranchId(entity.getBranchId());
        details.setNotifCode(entity.getNotifCode());

        // Basic Info
        details.setNotifName(entity.getNotifName());
        details.setNotifDescription(entity.getNotifDescription());
        details.setSmsEnabled(entity.getNotifSmsEnabled());
        details.setEmailEnabled(entity.getNotifEmailEnabled());
        details.setInAppEnabled(entity.getNotifInappEnabled());
        details.setWhatsAppEnabled(entity.getNotifWhatsappEnabled());



        // Audit Info
        details.setCreatedAt(entity.getCreatedDate());
        details.setUpdatedAt(entity.getUpdatedDate());

        Long createdById = entity.getCreatedBy();
        Long updatedById = entity.getUpdatedBy();

        Set<Long> actorIds = new HashSet<>(2);
        if (createdById != null) actorIds.add(createdById);
        if (updatedById != null) actorIds.add(updatedById);
        var actors = staffActorService.findAllByIds(actorIds);

        details.setCreator(createdById != null ? actors.get(createdById) : null);
        details.setUpdater(updatedById != null ? actors.get(updatedById) : null);

        return details;
    }


    public NotificationChannelDetails buildNotificationChannelDetailsFromId(String notiCode) {
        if (notiCode == null) {
            return null;
        }
        Optional<NotificationChannel> notificationChannelOpt = notificationChannelRepository.findTopByNotifCodeOrderByNotificationChannelIdDesc(notiCode);
        return buildNotificationChannelDetailsFromEntity(notificationChannelOpt.orElse(null));
    }

}
