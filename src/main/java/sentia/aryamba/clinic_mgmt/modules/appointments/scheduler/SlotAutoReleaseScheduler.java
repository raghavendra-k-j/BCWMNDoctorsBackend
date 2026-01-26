package sentia.aryamba.clinic_mgmt.modules.appointments.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptCancellationHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler for automatically releasing slots held by expired tentative appointments.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SlotAutoReleaseScheduler {

//    private final ApptRepo apptRepo;
//    private final ApptCancellationHelper apptCancellationHelper;
//    private final ApptConfigHelper apptConfigHelper;
//    private final DoctorSlotRepo doctorSlotRepo;

    //#region Scheduled Jobs

    /**
     * Scheduled job that finds and processes expired tentative appointments.
     */
    @Scheduled(fixedRateString = AppApptConfig.SLOT_RELEASE_INTERVAL_SPEL)
    public void releaseExpiredSlots() {
//        LocalDateTime now = LocalDateTime.now();
//        List<Long> expiredApptIds = apptRepo.findExpiredTentativeAppointmentIds(now);
//
//        if (expiredApptIds.isEmpty()) {
//            return;
//        }
//
//        log.info("Found {} expired tentative appointments to release", expiredApptIds.size());
//
//        int releasedCount = 0;
//        int errorCount = 0;
//
//        for (Long apptId : expiredApptIds) {
//            try {
//                processExpiredAppointment(apptId);
//                releasedCount++;
//            } catch (Exception e) {
//                errorCount++;
//                log.error("Failed to release slot for apptId: {}", apptId, e);
//            }
//        }
//
//        if (releasedCount > 0 || errorCount > 0) {
//            log.info("Slot auto-release completed: released={}, errors={}", releasedCount, errorCount);
//        }
    }

    //#endregion

    //#region Processing Logic

    /**
     * Processes a single expired appointment in its own transaction.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRES_NEW)
    public void processExpiredAppointment(Long apptId) {
//        LocalDateTime now = LocalDateTime.now();
//
//        // Fetch with lock to prevent race with payment webhook
//        ApptEntity appt = apptRepo.findByIdWithLock(apptId).orElse(null);
//        if (appt == null) {
//            return;
//        }
//
//        // Re-verify conditions after acquiring lock
//        if (!ApptStatus.TENTATIVE.equals(appt.getStatus())) {
//            return; // Already confirmed/cancelled by another process
//        }
//
//        if (appt.getHoldExpiresAt() == null || appt.getHoldExpiresAt().isAfter(now)) {
//            return; // Hold not expired or already cleared
//        }
//
//        // Fetch slot entity
//        DoctorSlotEntity slot = null;
//        if (appt.getSlotId() != null) {
//            slot = doctorSlotRepo.findById(appt.getSlotId()).orElse(null);
//            if (slot == null) {
//                log.warn("Slot {} not found for appointment {}", appt.getSlotId(), apptId);
//            }
//        }
//
//        // Get cancellation reason from config (facility-specific with default fallback)
//        String cancellationReason = apptConfigHelper.getSystemCancellationReasonPaymentTimeout(appt.getFacilityId());
//
//        // Perform system cancellation
//        var result = apptCancellationHelper.performSystemCancellation(
//                appt,
//                slot,
//                cancellationReason,
//                ApptCancelReasonCode.PAYMENT_TIMEOUT
//        );
//
//        // Log refund creation details
//        if (result.refundCreated()) {
//            log.info("System auto-cancellation: Created refund for appointment {}: {}",
//                    apptId, result.refund().getFinalRefundAmount());
//        }
//
//        // Register post-commit event for notifications
//        apptCancellationHelper.registerCancellationEvent(apptId);
    }

    //#endregion
}
