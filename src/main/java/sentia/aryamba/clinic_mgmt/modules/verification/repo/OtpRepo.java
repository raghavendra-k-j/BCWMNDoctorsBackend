package sentia.aryamba.clinic_mgmt.modules.verification.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;

import java.util.Optional;

/**
 * Repository for OTP entity operations.
 */
public interface OtpRepo extends JpaRepository<OtpEntity, Long> {
    /**
     * Find the latest OTP for a verification by created_at descending.
     */
    Optional<OtpEntity> findFirstByVerificationIdOrderByCreatedAtDesc(Long verificationId);

    /**
     * Count OTPs for a verification.
     */
    long countByVerificationId(Long verificationId);
}
