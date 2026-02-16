package sentia.aryamba.clinic_mgmt.modules.notification.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.notification.entities.MessagingTemplateEntity;

import java.util.Optional;

@Repository
public interface MessagingTemplateRepo extends JpaRepository<MessagingTemplateEntity, Long> {

    /**
     * Finds a facility-specific template override.
     */
    Optional<MessagingTemplateEntity> findByFacilityIdAndTemplateKey(Long facilityId, String templateKey);

    /**
     * Finds the default (global) template where facility_id is null.
     */
    Optional<MessagingTemplateEntity> findByFacilityIdIsNullAndTemplateKey(String templateKey);
}
