package sentia.aryamba.clinic_mgmt.modules.otpsession.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.otpsession.entities.OtpCodeEntity;

/**
 * Repository for OTP Code entity
 */
@Repository
public interface OtpCodeRepo extends JpaRepository<OtpCodeEntity, String> {
    // No methods for now
}