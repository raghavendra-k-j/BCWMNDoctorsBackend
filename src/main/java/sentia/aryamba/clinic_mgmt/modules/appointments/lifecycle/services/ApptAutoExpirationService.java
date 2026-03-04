package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;

/**
 * Service to automatically expire confirmed appointments that have passed their end time.
 * Runs periodically to mark no-show appointments as expired.
 * Code Review: COMPLETED
 * TODO: Not scalable for large number of appointments. Consider using a message queue.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptAutoExpirationService {

    private final ApptRepo apptRepo;
    private final ApptExpirationApi apptExpirationApi;
    private final ApptConfigHelper apptConfigHelper;

    /**
     * Periodically check for confirmed appointments that should be expired and process them.
     * Runs every 5 minutes.
     * Code Review: COMPLETED
     */
    @Scheduled(fixedDelay = 300000) // 5 minutes
    public void processExpiredAppointments() {
        log.debug("Starting scheduled job: Processing expired confirmed appointments.");

        // Get the expiry buffer from config (default 180 minutes)
        // Note: This uses a default facility ID of 1 for the config lookup
        // In a multi-tenant system, this should be enhanced to process per facility
        int expiryBufferMinutes = apptConfigHelper.getApptAutoExpiryBufferMinutes(1L);

        // If expiry is disabled (-1), skip processing
        if (expiryBufferMinutes < 0) {
            log.debug("Auto-expiry is disabled (buffer = -1). Skipping.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoffTime = now.minusMinutes(expiryBufferMinutes);

        List<Long> expiredApptIds = apptRepo.findExpiredConfirmedAppointmentIds(cutoffTime);

        if (expiredApptIds.isEmpty()) {
            log.debug("No expired confirmed appointments found.");
            return;
        }

        log.debug("Found {} expired confirmed appointments. Initiating expiration.", expiredApptIds.size());

        for (Long apptId : expiredApptIds) {
            try {
                processExpiration(apptId);
            } catch (Exception e) {
                log.error("Failed to auto-expire appointment ID: {}", apptId, e);
            }
        }

        log.debug("Completed scheduled job: Processing expired confirmed appointments.");
    }

    /**
     * Processes the expiration of a single appointment.
     * Code Review: COMPLETED
     */
    private void processExpiration(Long apptId) {
        log.debug("Auto-expiring appointment ID: {}", apptId);
        try {
            apptExpirationApi.expire(apptId, "Auto Expiration Failed");
            log.info("Successfully auto-expired appointment ID: {}", apptId);
        } catch (Exception e) {
            // Rethrow to be caught by the loop and logged as error
            throw new RuntimeException("Error invoking expiration API", e);
        }
    }
}