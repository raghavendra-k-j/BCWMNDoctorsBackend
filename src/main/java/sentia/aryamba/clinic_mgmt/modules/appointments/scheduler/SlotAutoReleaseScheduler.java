package sentia.aryamba.clinic_mgmt.modules.appointments.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptCancellationHelper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler for automatically releasing slots held by expired tentative appointments.
 *
 * <h2>Purpose</h2>
 * <p>When an appointment is created, it enters TENTATIVE status with a hold expiry time.
 * If payment is not completed before the hold expires, this scheduler releases the slot
 * back to available pool and cancels the appointment.</p>
 *
 * <h2>Configuration</h2>
 * <p>The scheduler interval is configurable via application properties:</p>
 * <pre>
 * appointments.scheduler.slot-release-interval-ms=120000
 * </pre>
 * <p>Default: 120000ms (2 minutes)</p>
 *
 * <h2>Transaction Safety</h2>
 * <p>Uses PESSIMISTIC_WRITE lock on appointments to handle race conditions with payment webhooks:</p>
 * <ul>
 *   <li><b>Scheduler first:</b> Cancels appointment → Payment sees CANCELLED status</li>
 *   <li><b>Payment first:</b> Confirms appointment → Scheduler sees CONFIRMED (skips)</li>
 * </ul>
 *
 * <h2>Shared Logic</h2>
 * <p>Uses {@link ApptCancellationHelper} for core cancellation operations (slot release,
 * status update, notification events) to maintain consistency with manual cancellations.</p>
 *
 * @see ApptCancellationHelper
 * @see ApptEntity#getHoldExpiresAt()
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SlotAutoReleaseScheduler {

    private final ApptRepo apptRepo;
    private final ApptCancellationHelper apptCancellationHelper;

    /**
     * Configuration property key for scheduler interval in milliseconds.
     */
    public static final String CONFIG_KEY_INTERVAL_MS = "appointments.scheduler.slot-release-interval-ms";

    /**
     * Default interval: 2 minutes (120000 ms)
     */
    public static final String DEFAULT_INTERVAL_MS = "120000";

    private static final String SYSTEM_CANCELLATION_REASON = "Payment timeout - auto-cancelled";

    /**
     * Scheduled job that finds and processes expired tentative appointments.
     */
    @Scheduled(fixedRateString = "${" + CONFIG_KEY_INTERVAL_MS + ":" + DEFAULT_INTERVAL_MS + "}")
    public void releaseExpiredSlots() {
        LocalDateTime now = LocalDateTime.now();
        List<Long> expiredApptIds = apptRepo.findExpiredTentativeAppointmentIds(now);

        if (expiredApptIds.isEmpty()) {
            return;
        }

        log.info("Found {} expired tentative appointments to release", expiredApptIds.size());

        int releasedCount = 0;
        int errorCount = 0;

        for (Long apptId : expiredApptIds) {
            try {
                processExpiredAppointment(apptId);
                releasedCount++;
            } catch (Exception e) {
                errorCount++;
                log.error("Failed to release slot for apptId: {}", apptId, e);
            }
        }

        if (releasedCount > 0 || errorCount > 0) {
            log.info("Slot auto-release completed: released={}, errors={}", releasedCount, errorCount);
        }
    }

    /**
     * Processes a single expired appointment in its own transaction.
     * Uses ApptCancellationHelper for the actual cancellation operations.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW)
    public void processExpiredAppointment(Long apptId) {
        LocalDateTime now = LocalDateTime.now();

        // Fetch with lock to prevent race with payment webhook
        ApptEntity appt = apptRepo.findByIdWithLock(apptId).orElse(null);
        if (appt == null) {
            return;
        }

        // Re-verify conditions after acquiring lock
        if (!ApptStatus.TENTATIVE.equals(appt.getStatus())) {
            return; // Already confirmed/cancelled by another process
        }

        if (appt.getHoldExpiresAt() == null || appt.getHoldExpiresAt().isAfter(now)) {
            return; // Hold not expired or already cleared
        }

        // Use shared cancellation helper
        apptCancellationHelper.performSystemCancellation(appt, SYSTEM_CANCELLATION_REASON);
    }
}
