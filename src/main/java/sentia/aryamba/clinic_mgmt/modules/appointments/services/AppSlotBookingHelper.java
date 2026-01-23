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
     */
    public static final List<String> BLOCKING_NEW_APPT_STATUSES = List.of(
            ApptStatus.TENTATIVE.getValue(),
            ApptStatus.CONFIRMED.getValue(),
            ApptStatus.COMPLETED.getValue()
    );

    //#endregion


    //#region Slot Validation


    /**
     * Fetches and locks the slot to prevent concurrent modifications, then validates its availability.
     * Checks if the slot adheres to business rules regarding past dates, minimum lead time, and future booking limits.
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
     * Validates time-based business rules for the appointment slot.
     * Ensures the slot is not in the past, meets the minimum lead time (cutoff) requirement, and is within the allowed booking window.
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

    //#endregion


    //#region Patient Overlap Validation

    /**
     * Checks for any existing appointments for the patient that overlap with the requested slot duration.
     * Supports checking for new appointments (create) or excluding a specific appointment (reschedule) to prevent conflicts.
     */
    public ApptEntity checkPatientOverlap(@NotNull String patientId, @NotNull LocalDateTime startsAt, @NotNull LocalDateTime endsAt, Long excludeApptId) {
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
            @NotNull LocalDateTime now,
            UserType actorType,
            Long actorId
    ) {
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
            @NotNull Long actorId
    ) {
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
     * Marks a slot as AVAILABLE and clears booking details.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void releaseSlot(
            @NotNull DoctorSlotEntity slot,
            @NotNull LocalDateTime now,
            @NotNull UserType actorType,
            @NotNull Long actorId
    ) {
        // Clone for Audit
        DoctorSlotEntity oldSlot = slot.clone();

        // Update Values
        slot.setStatus(SlotStatus.AVAILABLE);
        slot.setHoldExpiresAt(null);
        slot.setApptId(null);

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
    //#endregion


    /**
     * Retrieves the DoctorSlotEntity by slotId or throws DataIntegrityException if not found.
     * Code Review: COMPLETED
     */
    public DoctorSlotEntity getDoctorSlotByIdOrThrowDataIntegrityException(@NotNull Long slotId) {
        return doctorSlotRepo.findById(slotId).orElseThrow(() -> new DataIntegrityException("DoctorSlot not found for slotId: " + slotId));
    }

}
