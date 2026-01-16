package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MNotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.repository.NotificationChannelRepository;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffActorService;

@Service
@RequiredArgsConstructor
public class NotificationChannelHelperService {

    private final StaffActorService staffActorService;
    private final NotificationChannelRepository notificationChannelRepository;
    private final AppMessageSource ms;

    /**
     * Find notification channel by notification code within the scope of the current staff or return null if not found.
     */
    public NotificationChannel findByIdInScope(CurrentStaff currentStaff, String notiCode) {
        // TODO: validate currentStaff scope when branch logic is confirmed
        var entity = notificationChannelRepository.findTopByNotifCodeOrderByNotificationChannelIdDesc(notiCode);
        return entity.orElse(null);
    }

    public NotificationChannel findByIdInScopeOrThrow(CurrentStaff currentStaff, String notiCode) {
        var entity = findByIdInScope(currentStaff, notiCode);
        if (entity == null) {
            HttpError error = HttpError.notFound(ms.get(MNotificationChannel.NotificationChannel_not_found_title, ms.get(MNotificationChannel.NotificationChannel_not_found_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }

    public NotificationChannel findActiveByIdInScopeOrThrow(CurrentStaff currentStaff, String notiCode) {
        var entity = findByIdInScopeOrThrow(currentStaff, notiCode);
        if (Boolean.FALSE.equals(entity.getIsActive())) {
            HttpError error = HttpError.conflict(ms.get(MNotificationChannel.NotificationChannel_inactive_title, ms.get(MNotificationChannel.NotificationChannel_inactive_details)));
            throw HttpException.fromError(error);
        }
        return entity;
    }
}
