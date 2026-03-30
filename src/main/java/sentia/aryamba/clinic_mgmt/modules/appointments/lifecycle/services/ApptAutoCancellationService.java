package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service to automatically cancel appointments where the slot hold has expired.
 * Runs periodically to ensure resources are released.
 * Code Review: COMPLETED
 * TODO: Not scalable for large number of appointments. Consider using a message queue.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptAutoCancellationService {

    private final ApptRepo apptRepo;
    private final CancelApptApi cancelApptApi;

    /**
     * Periodically check for appointments with expired holds and cancel them.
     * Runs every 2 minutes.
     * Code Review: COMPLETED
     */
    @Scheduled(fixedDelay = 120000) // 2 minutes
    public void processExpiredApptHolds() {
        log.debug("Starting scheduled job: Processing expired appointment holds.");

        LocalDateTime now = LocalDateTime.now();
        List<Long> expiredApptIds = apptRepo.findExpiredTentativeAppointmentIds(now);

        if (expiredApptIds.isEmpty()) {
            log.debug("No appointments with expired holds found.");
            return;
        }

        log.debug("Found {} appointments with expired holds. Initiating cancellation.", expiredApptIds.size());

        for (Long apptId : expiredApptIds) {
            try {
                processCancellation(apptId);
            } catch (Exception e) {
                log.error("Failed to auto-cancel appointment ID: {}", apptId, e);
            }
        }

        log.debug("Completed scheduled job: Processing expired appointment holds.");
    }

    /**
     * Processes the cancellation of a single appointment.
     * Code Review: COMPLETED
     */
    private void processCancellation(Long apptId) {
        log.debug("Auto-cancelling appointment ID: {}", apptId);
        try {
            cancelApptApi.cancel(
                    apptId,
                    null,
                    null,
                    true,
                    null,
                    null,
                    "Auto Cancellation Failed"
            );
            log.info("Successfully auto-cancelled appointment ID: {}", apptId);
        } catch (Exception e) {
            // Rethrow to be caught by the loop and logged as error
            throw new RuntimeException("Error invoking cancel API", e);
        }
    }
}
