package sentia.aryamba.clinic_mgmt.modules.password.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import sentia.aryamba.clinic_mgmt.modules.password.models.EmailOtp;

import java.time.LocalDateTime;
import java.util.Optional;

public interface EmailOtpRepository extends JpaRepository<EmailOtp, Long> {
    Optional<EmailOtp> findTopByEmailOrderByCreatedAtDesc(String email);
    void deleteByExpiresAtBefore(LocalDateTime now);

}