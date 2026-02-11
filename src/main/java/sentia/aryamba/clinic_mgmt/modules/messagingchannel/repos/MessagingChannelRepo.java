package sentia.aryamba.clinic_mgmt.modules.messagingchannel.repos;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import sentia.aryamba.clinic_mgmt.modules.messagingchannel.entities.MessagingChannelEntity;

@Repository
public interface MessagingChannelRepo extends JpaRepository<MessagingChannelEntity, Long> {

    /**
     * Finds a messaging channel by its unique channel code.
     *
     * @param channelCode the unique code (e.g., 'REG_PATIENT')
     * @return Optional containing the MessagingChannelEntity if found
     */
    Optional<MessagingChannelEntity> findByChannelCode(String channelCode);

    /**
     * Checks if a messaging channel exists with the given channel code.
     *
     * @param channelCode the unique code to check
     * @return true if exists, false otherwise
     */
    boolean existsByChannelCode(String channelCode);
}
