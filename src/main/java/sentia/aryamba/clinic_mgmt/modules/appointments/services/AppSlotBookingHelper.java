package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class AppSlotBookingHelper {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final AppMessageSource ms;
    private final ApptConfigHelper apptConfigHelper;
    private final DateTimeUtils dateTimeUtils;
    private final AuditHelperService auditHelperService;

    //#region Constants

    /**
     * List of appointment statuses that block new appointment creation if overlapping.
     * Code Review: COMPLETED
     */
    public static final List<String> BLOCKING_NEW_APPT_STATUSES = List.of(ApptStatus.TENTATIVE.getValue(), ApptStatus.CONFIRMED.getValue(), ApptStatus.COMPLETED.getValue());

    //#endregion


    //#region Slot Validation


    /**
     * Retrieves the slot and verifies it is eligible for booking.
     * Availability, Booking Window (past, cutoff, future limit)
     * Code Review: COMPLETED
     */
    public ResEither<HttpError, DoctorSlotEntity> fetchAndVerifyBookableSlot(@NotNull Long facilityId, @NotNull Long slotId, @NotNull LocalDateTime currentTime, boolean isRescheduling) {

        // Fetch Slot
        DoctorSlotEntity doctorSlotEntity = doctorSlotRepo.findByFacilityIdAndSlotId(facilityId, slotId).orElse(null);
        if (doctorSlotEntity == null) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.common_slot_not_found_detail)));
        }

        // Slot must be available to proceed
        if (!SlotStatus.AVAILABLE.equals(doctorSlotEntity.getStatus())) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.common_slot_not_available_detail)));
        }

        // Time-based constraints (past, cutoff, future limit)
        HttpError bookingWindowError = validateBookingWindow(facilityId, doctorSlotEntity.getStartsAt(), currentTime, isRescheduling);
        if (bookingWindowError != null) {
            return ResEither.error(bookingWindowError);
        }

        // All validations passed
        return ResEither.value(doctorSlotEntity);
    }

    /**
     * Validates time-based business rules for the appointment slot.
     * Ensures the slot is not in the past, meets the minimum lead time requirement, and is within the allowed booking window.
     * Code Review: COMPLETED
     */
    private HttpError validateBookingWindow(Long facilityId, LocalDateTime slotStartsAt, LocalDateTime currentTime, boolean isRescheduling) {

        // Prevent booking slots in the past
        // Example: Current time is 10:00 AM, slot is at 9:30 AM → Rejected
        if (slotStartsAt.isBefore(currentTime)) {
            String formattedSlotStartsAt = dateTimeUtils.fmtDateTime(slotStartsAt);
            String formattedCurrentTime = dateTimeUtils.fmtDateTime(currentTime);
            return HttpError.badRequest(ms.get(MApptMgmt.common_slot_in_past_detail, formattedSlotStartsAt, formattedCurrentTime));
        }

        // Enforce minimum lead time (cutoff time)
        // Example: Cutoff is 30 min, current time is 10:00 AM, slot at 10:20 AM → Rejected
        // Slot must be at 10:30 AM or later
        int minAdvanceBookingMinutes = apptConfigHelper.getMinAdvanceBookingMinutes(facilityId, isRescheduling);
        LocalDateTime earliestAllowedTime = currentTime.plusMinutes(minAdvanceBookingMinutes);

        if (slotStartsAt.isBefore(earliestAllowedTime)) {
            String formattedEarliestAllowedTime = dateTimeUtils.fmtDateTime(earliestAllowedTime);
            return HttpError.badRequest(ms.get(MApptMgmt.common_slot_too_soon_detail, minAdvanceBookingMinutes, formattedEarliestAllowedTime));
        }

        // Enforce maximum future booking window
        // Example: Max booking is 7 days, today is Jan 1, slot on Jan 10 → Rejected
        // Slot must be on or before Jan 8
        LocalDate bookingLimitDate = apptConfigHelper.getBookingLimitDate(facilityId);
        LocalDate slotDate = slotStartsAt.toLocalDate();

        if (slotDate.isAfter(bookingLimitDate)) {
            String formattedLimitDate = dateTimeUtils.fmtDate(bookingLimitDate);
            return HttpError.badRequest(ms.get(MApptMgmt.common_slot_too_far_ahead_detail, formattedLimitDate));
        }

        // All time-based validations passed
        return null;
    }

    //#endregion


    //#region Patient Overlap Validation

    /**
     * Checks for any existing appointments for the patient that overlap with the requested slot duration.
     * Supports checking for new appointments (create) or excluding a specific appointment (reschedule) to prevent conflicts.
     * Code Review: COMPLETED
     */
    public ApptEntity findConflictingPatientAppt(@NotNull String patientId, @NotNull LocalDateTime startsAt, @NotNull LocalDateTime endsAt, Long excludeApptId) {
        List<ApptEntity> overlappingAppts;
        if (excludeApptId != null) {
            overlappingAppts = apptRepo.findOverlappingAppointmentsWithLockExcluding(patientId, startsAt, endsAt, BLOCKING_NEW_APPT_STATUSES, excludeApptId);
        } else {
            overlappingAppts = apptRepo.findOverlappingAppointmentsWithLock(patientId, startsAt, endsAt, BLOCKING_NEW_APPT_STATUSES);
        }
        return overlappingAppts.isEmpty() ? null : overlappingAppts.get(0);
    }
    //#endregion


    //#region Slot Holding, Booking, and Releasing

    /**
     * Marks a slot as BOOKED and clears any hold expiry.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void bookSlot(
            @NotNull DoctorSlotEntity slot,
            @NotNull Long confirmingApptId,
            @NotNull LocalDateTime now,
            UserType actorType,
            String actorId
    ) {
//        if (slot.getApptId() == null || !slot.getApptId().equals(confirmingApptId)) {
//            throw new IllegalStateException("Critical Data Error: Slot-Appt mismatch during booking for " +
//                    "slot id " + slot.getSlotId() + " and appt id " + confirmingApptId);
//        }

        // Clone for Audit
        DoctorSlotEntity oldSlot = slot.clone();

        // Update the Values
        slot.setStatus(SlotStatus.BOOKED);
        slot.setHoldExpiresAt(null);

        slot.setUpdatedAt(now);
        if (actorId != null && actorType != null) {
            slot.setUpdatedByUserType(actorType);
            slot.setUpdatedBy(actorId);
        } else {
            slot.setUpdatedByUserType(null);
            slot.setUpdatedBy(null);
        }

        // Save
        doctorSlotRepo.save(slot);

        // Audit
        auditHelperService.auditUpdates(slot, oldSlot, actorType, actorId);
    }

    /**
     * Marks a slot as ON_HOLD with expiry time and links it to an appointment.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void holdSlot(
            @NotNull DoctorSlotEntity slot,
            @NotNull LocalDateTime holdExpiresAt,
            @NotNull Long apptId,
            @NotNull LocalDateTime now,
            @NotNull UserType actorType,
            @NotNull String actorId) {
        // Clone for Audit
        DoctorSlotEntity oldSlot = slot.clone();

        // Update Values
        slot.setStatus(SlotStatus.ON_HOLD);
        slot.setHoldExpiresAt(holdExpiresAt);
        slot.setApptId(apptId);

        slot.setUpdatedAt(now);
        slot.setUpdatedByUserType(actorType);
        slot.setUpdatedBy(actorId);

        // Save
        doctorSlotRepo.save(slot);

        // Audit
        auditHelperService.auditUpdates(slot, oldSlot, actorType, actorId);
    }

    /**
     * Marks a slotEntity as AVAILABLE and clears booking details.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void releaseSlot(
            @NotNull DoctorSlotEntity slotEntity,
            @NotNull Long expectedApptId,
            @NotNull LocalDateTime now,
            @NotNull UserType actorType,
            @NotNull String actorId
    ) {
        if (slotEntity.getApptId() != null && !slotEntity.getApptId().equals(expectedApptId)) {
            throw new IllegalStateException(String.format(
                    "Critical Data Integrity Error: Attempting to release Slot %d for Appt %d, but it is currently linked to Appt %d",
                    slotEntity.getSlotId(), expectedApptId, slotEntity.getApptId()
            ));
        }

        // Clone for Audit
        DoctorSlotEntity oldSlot = slotEntity.clone();

        // Update Values
        slotEntity.setStatus(SlotStatus.AVAILABLE);
        slotEntity.setHoldExpiresAt(null);
        slotEntity.setApptId(null);

        slotEntity.setUpdatedAt(now);
        if (actorId != null && actorType != null) {
            slotEntity.setUpdatedByUserType(actorType);
            slotEntity.setUpdatedBy(actorId);
        } else {
            slotEntity.setUpdatedByUserType(null);
            slotEntity.setUpdatedBy(null);
        }

        // Save
        doctorSlotRepo.save(slotEntity);

        // Audit
        auditHelperService.auditUpdates(slotEntity, oldSlot, actorType, actorId);
    }
    //#endregion

    //#region Fetch Slot

    /**
     * Fetches a slot by facility ID and slot ID, throwing DataIntegrityException if not found.
     * Code Review: COMPLETED
     */
    public DoctorSlotEntity fetchAndAssertSlotByFacilityIdAndSlotId(@NotNull Long facilityId, @NotNull Long slotId) {
        DoctorSlotEntity doctorSlotEntity = doctorSlotRepo.findByFacilityIdAndSlotId(facilityId, slotId).orElse(null);
        if (doctorSlotEntity == null) {
            throw new DataIntegrityException("Data integrity error: Slot not found for the given facility and slot ID.")
                    .addDataItem("facilityId", facilityId)
                    .addDataItem("slotId", slotId);
        }
        return doctorSlotEntity;
    }
}
