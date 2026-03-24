package sentia.aryamba.clinic_mgmt.modules.otpsession.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpSessionEntity;

/**
 * Repository for OTP Session entity
 */
@Repository
public interface OtpSessionRepo extends JpaRepository<OtpSessionEntity, String> {
    // No methods for now
}