package sentia.aryamba.clinic_mgmt.modules.appointments.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler to automatically release slots that have been on hold past their expiry time.
 * 
 * <h3>How it works:</h3>
 * <ol>
 *   <li>When an appointment is created, holdExpiresAt is calculated based on facility-specific timeout config</li>
 *   <li>This scheduler runs every 2 minutes and finds all TENTATIVE appointments where holdExpiresAt < NOW</li>
 *   <li>For each expired appointment, it releases the slot and cancels the appointment</li>
 * </ol>
 * 
 * <h3>Transaction Safety:</h3>
 * <p>Uses PESSIMISTIC_WRITE lock on appointments to prevent race conditions with payment webhooks.
 * If a payment comes in simultaneously:</p>
 * <ul>
 *   <li>Scenario 1: Scheduler acquires lock first → Cancels appointment → Payment webhook sees CANCELLED status</li>
 *   <li>Scenario 2: Payment webhook acquires lock first → Confirms appointment → Scheduler sees CONFIRMED status (skips)</li>
 * </ul>
 * 
 * <h3>Efficiency:</h3>
 * <p>The holdExpiresAt approach is more efficient than the previous createdAt-based approach because:</p>
 * <ul>
 *   <li>Per-facility timeout is pre-calculated at booking time</li>
 *   <li>No need to fetch facility configs during the scheduled job</li>
 *   <li>Single simple comparison: holdExpiresAt < NOW</li>
 * </ul>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class SlotAutoReleaseScheduler {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;

    private static final String SYSTEM_CANCELLATION_REASON = "Payment timeout - auto-cancelled";

    /**
     * Runs every 2 minutes to check for expired tentative appointments.
     * Releases their slots back to AVAILABLE status and cancels the appointments.
     * 
     * Uses READ_COMMITTED isolation to allow other transactions to proceed
     * while still having consistent reads within this transaction.
     */
    @Scheduled(fixedRate = 120000) // Every 2 minutes
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void releaseExpiredSlots() {
        log.debug("Starting slot auto-release check at {}", LocalDateTime.now());

        LocalDateTime now = LocalDateTime.now();
        
        // Query uses PESSIMISTIC_WRITE lock to prevent race conditions
        List<ApptEntity> expiredAppts = apptRepo.findExpiredTentativeAppointmentsWithLock(now);

        if (expiredAppts.isEmpty()) {
            log.debug("No expired tentative appointments found");
            return;
        }

        log.info("Found {} expired tentative appointments to release", expiredAppts.size());

        int releasedCount = 0;
        int errorCount = 0;

        for (ApptEntity appt : expiredAppts) {
            try {
                releaseSlotForAppointment(appt);
                releasedCount++;
            } catch (Exception e) {
                errorCount++;
                log.error("Failed to release slot for apptId: {}, slotId: {}", 
                        appt.getApptId(), appt.getSlotId(), e);
            }
        }

        log.info("Slot auto-release completed: released={}, errors={}, total={}", 
                releasedCount, errorCount, expiredAppts.size());
    }

    /**
     * Releases the slot for a given appointment and cancels the appointment.
     * 
     * @param appt The appointment whose slot should be released
     */
    private void releaseSlotForAppointment(ApptEntity appt) {
        Long slotId = appt.getSlotId();
        Long apptId = appt.getApptId();

        // 1. Release the slot if it exists and is ON_HOLD or BOOKED
        if (slotId != null) {
            DoctorSlotEntity slot = doctorSlotRepo.findById(slotId).orElse(null);
            
            if (slot != null) {
                // Verify the slot belongs to this appointment (data integrity check)
                if (slot.getAppointmentId() != null && !slot.getAppointmentId().equals(apptId)) {
                    log.warn("Slot {} is linked to different appointment {} (expected {}), skipping slot release", 
                            slotId, slot.getAppointmentId(), apptId);
                } else if (SlotStatus.ON_HOLD.equals(slot.getStatus()) || SlotStatus.BOOKED.equals(slot.getStatus())) {
                    // Release the slot
                    slot.setStatus(SlotStatus.AVAILABLE);
                    slot.setHoldExpiresAt(null);
                    slot.setAppointmentId(null);
                    slot.setUpdatedBy(null); // System action
                    doctorSlotRepo.save(slot);
                    log.debug("Released slot {} for expired apptId: {}", slotId, apptId);
                } else {
                    log.debug("Slot {} already in status {}, no release needed", slotId, slot.getStatus());
                }
            } else {
                log.warn("Slot {} not found for apptId: {}", slotId, apptId);
            }
        }

        // 2. Cancel the appointment and clear hold expiry
        appt.setStatus(ApptStatus.CANCELLED);
        appt.setCancelledAt(LocalDateTime.now());
        appt.setCancellationReason(SYSTEM_CANCELLATION_REASON);
        appt.setHoldExpiresAt(null); // Clear so it won't be picked up again
        apptRepo.save(appt);

        log.debug("Auto-cancelled expired apptId: {} (hold expired at: {})", 
                apptId, appt.getHoldExpiresAt());
    }
}
