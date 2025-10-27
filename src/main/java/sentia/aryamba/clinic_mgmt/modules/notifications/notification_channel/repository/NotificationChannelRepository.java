package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.facility.entity.Facility;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;

import java.util.Optional;

@Repository
public interface NotificationChannelRepository extends JpaRepository<NotificationChannel, String>, JpaSpecificationExecutor<NotificationChannel> {
    Optional<NotificationChannel> findByNotifCode(String notifCode);
    boolean existsByNotifCode(String notifCode);
}