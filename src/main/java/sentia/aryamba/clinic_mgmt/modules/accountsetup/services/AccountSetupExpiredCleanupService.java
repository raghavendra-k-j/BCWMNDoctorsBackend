package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRepo;

import java.time.LocalDateTime;

/**
 * Periodically removes expired account-setup rows so short-lived setup state does
 * not accumulate indefinitely in the database.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountSetupExpiredCleanupService {

    /** Runs the cleanup once per day. */
    private static final long CLEANUP_INTERVAL_MS = 86400000L;

    private final AccountSetupRepo accountSetupRepo;

    /**
     * Deletes account-setup rows whose expiry timestamp has already passed.
     * The job is intentionally simple because the table stores only temporary flow state.
     */
    @Transactional
    @Scheduled(fixedDelay = CLEANUP_INTERVAL_MS)
    public void cleanupExpiredAccountSetupRows() {
        LocalDateTime cutoffTime = LocalDateTime.now();
        long deletedRows = accountSetupRepo.deleteByExpiresAtBefore(cutoffTime);

        if (deletedRows > 0) {
            log.info("Deleted {} expired account-setup rows.", deletedRows);
            return;
        }

        log.debug("No expired account-setup rows found for cleanup.");
    }
}
