package sentia.aryamba.clinic_mgmt.modules.messaging.templates;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MessagingTemplateRepo extends JpaRepository<MessagingTemplateEntity, Long> {

    Optional<MessagingTemplateEntity> findByFacilityIdAndTemplateKey(Long facilityId, String templateKey);
    
    @Query("SELECT mt FROM MessagingTemplateEntity mt WHERE mt.facilityId IS NULL AND mt.templateKey = :templateKey")
    Optional<MessagingTemplateEntity> findDefaultTemplateByTemplateKey(String templateKey);

}
