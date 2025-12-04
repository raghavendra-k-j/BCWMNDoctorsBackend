package sentia.aryamba.clinic_mgmt.modules.password.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import sentia.aryamba.clinic_mgmt.modules.password.repo.EmailOtpRepository;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class OtpCleanupScheduler {

    private final EmailOtpRepository otpRepository;

    @Scheduled(fixedRate = 600000) // every 10 minutes
    public void cleanExpiredOtps() {
        otpRepository.deleteByExpiresAtBefore(LocalDateTime.now());
    }
}
