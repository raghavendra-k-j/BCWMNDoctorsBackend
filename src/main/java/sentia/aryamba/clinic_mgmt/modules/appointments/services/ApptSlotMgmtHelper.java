package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class ApptSlotMgmtHelper {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final AppMessageSource ms;
    private final ApptConfigHelper apptConfigHelper;
    private final DateTimeUtils dateTimeUtils;

    /**
     * List of appointment statuses that block new appointment creation if overlapping
     */
    public static final List<String> BLOCKING_NEW_APPT_STATUSES = List.of(
            ApptStatus.TENTATIVE.getValue(),
            ApptStatus.CONFIRMED.getValue(),
            ApptStatus.COMPLETED.getValue()
    );


    /**
     * Fetches and locks a slot, validating it's available for booking.
     * Performs comprehensive validation including:
     * - Slot existence check, Slot availability status, Past slot prevention
     * - Minimum lead time (cutoff time) enforcement, Maximum future booking window validation
     * <p>
     * Uses PESSIMISTIC_WRITE lock to prevent concurrent bookings and race conditions.
     *
     * @param facilityId     The facility ID where the slot belongs
     * @param slotId         The unique identifier of the slot to validate and lock
     * @param currentTime    The current timestamp used for time-based validations
     * @param isRescheduling Whether this validation is for rescheduling an existing appointment.
     *                       When true, uses reschedule cutoff time configuration.
     *                       When false, uses new appointment cutoff time configuration.
     * @return ResEither containing:
     * - Error: HttpError with appropriate message if validation fails
     * - Value: DoctorSlotEntity if all validations pass and slot is locked
     */
    public ResEither<HttpError, DoctorSlotEntity> validateAndLockSlot(
            @NotNull Long facilityId,
            @NotNull Long slotId,
            @NotNull LocalDateTime currentTime,
            boolean isRescheduling) {

        // Lock and fetch slot using pessimistic write lock
        var doctorSlotEntity = doctorSlotRepo.findByFacilityIdAndSlotIdWithLock(facilityId, slotId).orElse(null);
        if (doctorSlotEntity == null) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.common_slot_not_found_detail)));
        }

        // Slot must be AVAILABLE to proceed
        if (!SlotStatus.AVAILABLE.equals(doctorSlotEntity.getStatus())) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.common_slot_not_available_detail)));
        }

        // Time-based constraints (past, cutoff, future limit)
        HttpError timeValidationError = validateSlotTimeConstraints(facilityId, doctorSlotEntity, currentTime, isRescheduling);
        if (timeValidationError != null) {
            return ResEither.error(timeValidationError);
        }

        // All validations passed - return locked slot
        return ResEither.value(doctorSlotEntity);
    }

    /**
     * Validates time-based constraints for slot booking.
     * Enforces business rules around when appointments can be booked.
     * <p>
     * Performs three validations:
     * 1. Past Prevention: Ensures slot start time is not in the past
     * 2. Cutoff Time: Ensures minimum lead time before appointment (e.g., 30 min buffer)
     * 3. Future Limit: Ensures slot is within maximum advance booking window (e.g., 7 days)
     *
     * @param facilityId     The facility ID for configuration lookup
     * @param slot           The slot entity to validate
     * @param currentTime    The current timestamp for comparison
     * @param isRescheduling Whether this is for rescheduling (affects cutoff time rules)
     * @return HttpError if any validation fails, null if all validations pass
     */
    private HttpError validateSlotTimeConstraints(
            Long facilityId,
            DoctorSlotEntity slot,
            LocalDateTime currentTime,
            boolean isRescheduling) {

        LocalDateTime slotStartTime = slot.getStartsAt();

        // Prevent booking slots in the past
        // Example: Current time is 10:00 AM, slot is at 9:30 AM → Rejected
        if (slotStartTime.isBefore(currentTime)) {
            String formattedTime = dateTimeUtils.fmtDateTime(slotStartTime);
            String formattedCurrentTime = dateTimeUtils.fmtDateTime(currentTime);
            return HttpError.badRequest(ms.get(MApptMgmt.common_slot_in_past_detail, formattedTime, formattedCurrentTime));
        }

        // Enforce minimum lead time (cutoff time)
        // Example: Cutoff is 30 min, current time is 10:00 AM, slot at 10:20 AM → Rejected
        // Slot must be at 10:30 AM or later
        int minAdvanceBookingMinutes = apptConfigHelper.getMinAdvanceBookingMinutes(facilityId, isRescheduling);
        LocalDateTime earliestAllowedTime = currentTime.plusMinutes(minAdvanceBookingMinutes);

        if (slotStartTime.isBefore(earliestAllowedTime)) {
            String formattedEarliestAllowedTime = dateTimeUtils.fmtDateTime(earliestAllowedTime);
            return HttpError.badRequest(ms.get(MApptMgmt.common_slot_too_soon_detail, minAdvanceBookingMinutes, formattedEarliestAllowedTime));
        }

        // Enforce maximum future booking window
        // Example: Max booking is 7 days, today is Jan 1, slot on Jan 10 → Rejected
        // Slot must be on or before Jan 8
        LocalDate bookingLimitDate = apptConfigHelper.getBookingLimitDate(facilityId);
        LocalDate slotDate = slotStartTime.toLocalDate();

        if (slotDate.isAfter(bookingLimitDate)) {
            String formattedLimitDate = dateTimeUtils.fmtDate(bookingLimitDate);
            return HttpError.badRequest(ms.get(MApptMgmt.common_slot_too_far_ahead_detail, formattedLimitDate));
        }

        // All time-based validations passed
        return null;
    }


    /**
     * Checks for overlapping appointments for a patient.
     * Uses PESSIMISTIC_WRITE to prevent race conditions.
     * Works for both:
     * - Create: pass excludeApptId as null
     * - Reschedule: pass excludeApptId to exclude current appointment from check
     *
     * @param patientId     The patient ID
     * @param startsAt      The appointment start time
     * @param endsAt        The appointment end time
     * @param excludeApptId The appointment ID to exclude from check (for reschedule), or null for create
     * @return first overlapping ApptEntity found, or null if none found
     */
    public ApptEntity checkPatientOverlap(@NotNull Long patientId, @NotNull LocalDateTime startsAt, @NotNull LocalDateTime endsAt, Long excludeApptId) {
        List<ApptEntity> overlappingAppts;
        if (excludeApptId != null) {
            overlappingAppts = apptRepo.findOverlappingAppointmentsWithLockExcluding(patientId, startsAt, endsAt, BLOCKING_NEW_APPT_STATUSES, excludeApptId);
        } else {
            overlappingAppts = apptRepo.findOverlappingAppointmentsWithLock(patientId, startsAt, endsAt, BLOCKING_NEW_APPT_STATUSES);
        }
        return overlappingAppts.isEmpty() ? null : overlappingAppts.get(0);
    }

    /**
     * Marks a slot as BOOKED and clears any hold expiry.
     *
     * @param slot    The slot to book
     * @param staffId The staff ID performing the action
     */
    public void bookSlot(@NotNull DoctorSlotEntity slot, @NotNull Long staffId) {
        slot.setStatus(SlotStatus.BOOKED);
        slot.setHoldExpiresAt(null);
        slot.setUpdatedBy(staffId);
        doctorSlotRepo.save(slot);
    }

    /**
     * Marks a slot as ON_HOLD with expiry time and links it to an appointment id.
     *
     * @param slot          The slot to hold
     * @param staffId       The staff ID performing the action
     * @param holdExpiresAt When the hold expires (for auto-release)
     * @param appointmentId The appointment ID that is holding this slot
     */
    public void holdSlot(@NotNull DoctorSlotEntity slot, @NotNull Long staffId, @NotNull LocalDateTime holdExpiresAt, @NotNull Long appointmentId) {
        slot.setStatus(SlotStatus.ON_HOLD);
        slot.setHoldExpiresAt(holdExpiresAt);
        slot.setAppointmentId(appointmentId);
        slot.setUpdatedBy(staffId);
        doctorSlotRepo.save(slot);
    }

    /**
     * Marks a slot as AVAILABLE
     * Clears the hold expiry and appointment id.
     *
     * @param slot    The slot to release
     * @param staffId The staff ID performing the action or null for system
     */
    public void releaseSlot(@NotNull DoctorSlotEntity slot, Long staffId) {
        slot.setStatus(SlotStatus.AVAILABLE);
        slot.setHoldExpiresAt(null);
        slot.setAppointmentId(null);
        slot.setUpdatedBy(staffId);
        doctorSlotRepo.save(slot);
    }

}
