package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MStaffMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class ApptSlotValidationService {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final DoctorRepo doctorRepo;
    private final AppMessageSource ms;
    private final StaffRepo staffRepo;

    // Statuses that block new appointments
    public static final List<String> BLOCKING_NEW_APPT_STATUSES = List.of(
            ApptStatus.TENTATIVE.getValue(),
            ApptStatus.CONFIRMED.getValue(),
            ApptStatus.COMPLETED.getValue()
    );

    /**
     * Fetches and locks a slot, validating it's available for booking.
     * Uses PESSIMISTIC_WRITE to prevent concurrent booking.
     *
     * @return ResEither with HttpError on failure or SlotValidationResult on success
     */
    public ResEither<HttpError, DoctorSlotEntity> validateAndLockSlot(@NotNull Long slotId, @NotNull Long facilityId) {
        log.debug("Validating and locking slot: {}", slotId);

        // Lock and fetch slot
        var slotOpt = doctorSlotRepo.findByIdWithLock(slotId);
        if (slotOpt.isEmpty()) {
            log.debug("Slot not found: {}", slotId);
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.common_slot_not_found_detail)));
        }
        DoctorSlotEntity slot = slotOpt.get();

        // Check slot is available
        if (!SlotStatus.AVAILABLE.equals(slot.getStatus())) {
            log.debug("Slot {} is not available, status: {}", slotId, slot.getStatus());
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.common_slot_not_available_detail)));
        }

        // Check the slot belong to same facility
        var staffExists = staffRepo.existsByFacilityIdAndStaffId(facilityId, slot.getDoctorId());
        if (!staffExists) {
            log.debug("Slot {} does not belong to facility {}", slotId, facilityId);
            return ResEither.error(HttpError.badRequest(ms.get(MStaffMgmt.common_staff_not_found_details)));
        }

        return ResEither.value(slot);
    }

    /**
     * Checks for overlapping appointments for a patient.
     * Uses PESSIMISTIC_WRITE to prevent race conditions.
     * <p>
     * Works for both:
     * - Create: pass excludeApptId as null
     * - Reschedule: pass excludeApptId to exclude current appointment from check
     *
     * @return ResEither with conflicting ApptEntity on overlap, or null Void on success
     */
    public ResEither<ApptEntity, Void> checkPatientOverlap(@NotNull Long patientId, @NotNull LocalDateTime startsAt, @NotNull LocalDateTime endsAt, Long excludeApptId) {
        log.debug("Checking patient overlap - patient: {}, time: {} to {}, exclude: {}", patientId, startsAt, endsAt, excludeApptId);

        List<ApptEntity> overlappingAppts;
        if (excludeApptId != null) {
            // For reschedule - exclude the current appointment
            overlappingAppts = apptRepo.findOverlappingAppointmentsWithLockExcluding(patientId, startsAt, endsAt, BLOCKING_NEW_APPT_STATUSES, excludeApptId);
        } else {
            // For create - check all appointments
            overlappingAppts = apptRepo.findOverlappingAppointmentsWithLock(patientId, startsAt, endsAt, BLOCKING_NEW_APPT_STATUSES);
        }

        if (!overlappingAppts.isEmpty()) {
            ApptEntity conflictAppt = overlappingAppts.get(0);
            log.debug("Patient {} has overlapping appointment: {} ({} to {})", patientId, conflictAppt.getApptId(), conflictAppt.getStartsAt(), conflictAppt.getEndsAt());
            return ResEither.error(conflictAppt);
        }

        log.debug("No overlapping appointments found for patient: {}", patientId);
        return ResEither.value(null);
    }

    /**
     * Marks a slot as BOOKED.
     */
    public void bookSlot(@NotNull DoctorSlotEntity slot, @NotNull Long staffId) {
        log.debug("Booking slot: {}", slot.getSlotId());
        slot.setStatus(SlotStatus.BOOKED);
        slot.setUpdatedBy(staffId);
        doctorSlotRepo.save(slot);
        log.debug("Slot {} marked as BOOKED", slot.getSlotId());
    }

    /**
     * Marks a slot as ON_HOLD with expiry time and links it to an appointment.
     *
     * @param slot           The slot to hold
     * @param staffId        The staff ID performing the action
     * @param holdExpiresAt  When the hold expires (for auto-release)
     * @param appointmentId  The appointment ID that is holding this slot
     */
    public void holdSlot(@NotNull DoctorSlotEntity slot, @NotNull Long staffId,
                         @NotNull LocalDateTime holdExpiresAt, @NotNull Long appointmentId) {
        log.debug("Holding slot {} for appointment {}, expires at {}", slot.getSlotId(), appointmentId, holdExpiresAt);
        slot.setStatus(SlotStatus.ON_HOLD);
        slot.setHoldExpiresAt(holdExpiresAt);
        slot.setAppointmentId(appointmentId);
        slot.setUpdatedBy(staffId);
        doctorSlotRepo.save(slot);
        log.debug("Slot {} marked as ON_HOLD, linked to appointment {}", slot.getSlotId(), appointmentId);
    }

    /**
     * Marks a slot as AVAILABLE (for rescheduling/cancellation).
     * Clears the hold expiry and appointment link.
     */
    public void releaseSlot(@NotNull DoctorSlotEntity slot, Long staffId) {
        log.debug("Releasing slot: {}", slot.getSlotId());
        slot.setStatus(SlotStatus.AVAILABLE);
        slot.setHoldExpiresAt(null);
        slot.setAppointmentId(null);
        slot.setUpdatedBy(staffId);
        doctorSlotRepo.save(slot);
        log.debug("Slot {} released to AVAILABLE", slot.getSlotId());
    }
}
