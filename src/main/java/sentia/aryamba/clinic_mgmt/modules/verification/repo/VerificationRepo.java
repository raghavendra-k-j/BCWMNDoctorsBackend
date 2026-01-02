package sentia.aryamba.clinic_mgmt.modules.verification.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.VerificationEntity;

import java.util.Optional;

/**
 * Repository for verification entity operations.
 */
public interface VerificationRepo extends JpaRepository<VerificationEntity, Long> {
    Optional<VerificationEntity> findByActionId(String actionId);
}