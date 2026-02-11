package sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.repository;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.notifications.notification_channel.entity.NotificationChannel;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationChannelRepository extends JpaRepository<NotificationChannel, String>, JpaSpecificationExecutor<NotificationChannel> {
    Optional<NotificationChannel> findTopByNotifCodeOrderByNotificationChannelIdDesc(String notifCode);
    Optional<NotificationChannel> findByNotifCode(String notifCode);

    Optional<NotificationChannel> findByNotifName(String notifCode);

    boolean existsByNotifCode(String notifCode);

    boolean existsByBranchIdAndNotifName(Long branchId, @NotBlank @Size(max = EntityConst.PERSON_NAME_PART_MAX_LEN) String notifCode);

    boolean existsByNotifCodeAndIsActiveTrue(String notifCode);

    List<NotificationChannel> findByIsActiveTrue();
}