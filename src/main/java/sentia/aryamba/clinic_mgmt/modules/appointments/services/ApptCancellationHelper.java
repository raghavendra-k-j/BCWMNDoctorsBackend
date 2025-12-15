package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;

import java.time.LocalDateTime;

/**
 * Helper class for shared appointment cancellation logic.
 *
 * <h2>Purpose</h2>
 * <p>Provides common cancellation operations used by both manual cancellation
 * ({@link CancelApptService}) and auto-cancellation ({@link sentia.aryamba.clinic_mgmt.modules.appointments.scheduler.SlotAutoReleaseScheduler}).</p>
 *
 * <h2>Shared Operations</h2>
 * <ul>
 *   <li>Appointment status update to CANCELLED</li>
 *   <li>Slot release (ON_HOLD/BOOKED → AVAILABLE)</li>
 *   <li>Post-commit event registration for notifications</li>
 * </ul>
 *
 * <h2>Transaction Notes</h2>
 * <p>All methods expect to be called within an active transaction.
 * Post-commit events are registered to execute after the transaction commits successfully.</p>
 *
 * @see CancelApptService
 * @see ApptCancelledEventService
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ApptCancellationHelper {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptCancelledEventService apptCancelledEventService;

    /**
     * Updates appointment to CANCELLED status with all related fields.
     * Does NOT release slot or create refund - caller handles those.
     *
     * @param appt               The appointment to cancel
     * @param reason             Cancellation reason
     * @param cancelledByStaffId Staff ID who cancelled (null for patient/system)
     * @param cancelledByPatientId Patient ID who cancelled (null for staff/system)
     */
    public void markAsCancelled(
            ApptEntity appt,
            String reason,
            Long cancelledByStaffId,
            Long cancelledByPatientId) {

        LocalDateTime now = LocalDateTime.now();

        appt.setStatus(ApptStatus.CANCELLED);
        appt.setCancelledAt(now);
        appt.setCancellationReason(reason);
        appt.setHoldExpiresAt(null);
        appt.setCancelledByStaffId(cancelledByStaffId);
        appt.setCancelledByPatientId(cancelledByPatientId);

        if (cancelledByStaffId != null) {
            appt.setUpdatedBy(cancelledByStaffId);
        }

        apptRepo.save(appt);
    }

    /**
     * Releases the slot back to AVAILABLE status.
     * Used by scheduler for system cancellations (no staffId for updatedBy).
     *
     * @param appt The appointment whose slot should be released
     */
    public void releaseSlotForSystemCancellation(ApptEntity appt) {
        Long slotId = appt.getSlotId();
        if (slotId == null) {
            return;
        }

        DoctorSlotEntity slot = doctorSlotRepo.findById(slotId).orElse(null);
        if (slot == null) {
            log.warn("Slot {} not found for apptId: {}", slotId, appt.getApptId());
            return;
        }

        // Verify slot belongs to this appointment
        if (slot.getAppointmentId() != null && !slot.getAppointmentId().equals(appt.getApptId())) {
            log.warn("Slot {} linked to different appointment {}, skipping release", slotId, slot.getAppointmentId());
            return;
        }

        // Release only if ON_HOLD or BOOKED
        if (SlotStatus.ON_HOLD.equals(slot.getStatus()) || SlotStatus.BOOKED.equals(slot.getStatus())) {
            slot.setStatus(SlotStatus.AVAILABLE);
            slot.setHoldExpiresAt(null);
            slot.setAppointmentId(null);
            slot.setUpdatedBy(null);
            doctorSlotRepo.save(slot);
        }
    }

    /**
     * Performs system-initiated cancellation (no actor).
     * Used by scheduler for payment timeout cancellations.
     * Releases slot and updates appointment status.
     *
     * @param appt   The appointment to cancel
     * @param reason System cancellation reason
     */
    public void performSystemCancellation(ApptEntity appt, String reason) {
        releaseSlotForSystemCancellation(appt);
        markAsCancelled(appt, reason, null, null);
        registerCancellationEvent(appt.getApptId());
    }

    /**
     * Registers a post-commit synchronization to trigger cancellation events.
     * Events are processed after the transaction commits successfully.
     *
     * @param apptId The cancelled appointment ID
     */
    public void registerCancellationEvent(Long apptId) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptCancelledEventService.handle(apptId);
            }
        });
    }
}
