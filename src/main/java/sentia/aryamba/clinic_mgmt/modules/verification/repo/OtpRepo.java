package sentia.aryamba.clinic_mgmt.modules.verification.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.verification.entities.OtpEntity;
import sentia.aryamba.clinic_mgmt.modules.verification.models.OtpStatus;

import java.util.List;
import java.util.Optional;

/**
 * Repository for OTP entity operations.
 */
public interface OtpRepo extends JpaRepository<OtpEntity, Long> {

    /**
     * Find all OTPs for a given verification ID.
     */
    List<OtpEntity> findByVerificationId(Long verificationId);

    /**
     * Find the latest OTP for a verification by created_at descending.
     */
    Optional<OtpEntity> findFirstByVerificationIdOrderByCreatedAtDesc(Long verificationId);

    /**
     * Find OTPs by verification ID and status.
     */
    List<OtpEntity> findByVerificationIdAndStatus(Long verificationId, OtpStatus status);

    /**
     * Count OTPs for a verification.
     */
    long countByVerificationId(Long verificationId);
}
