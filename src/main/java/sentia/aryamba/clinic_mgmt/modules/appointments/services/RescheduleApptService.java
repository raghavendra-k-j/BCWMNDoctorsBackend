package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRescheduleEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RescheduleApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRescheduleRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

import java.time.LocalDateTime;

/**
 * Service for handling appointment rescheduling by staff.
 *
 * <h2>Features</h2>
 * <ul>
 *   <li>Staff-only operation (requires {@code ONLINE_APPOINTMENTS_RESCHEDULE} permission)</li>
 *   <li>Changes appointment to a new time slot</li>
 *   <li>Automatically releases old slot and books new slot</li>
 *   <li>Maintains reschedule history for audit</li>
 *   <li>Triggers post-commit events for notifications</li>
 * </ul>
 *
 * <h2>Validations</h2>
 * <ul>
 *   <li><b>Status:</b> Only TENTATIVE or CONFIRMED appointments can be rescheduled</li>
 *   <li><b>Same slot:</b> Cannot reschedule to the same slot</li>
 *   <li><b>Lead time:</b> Must reschedule before the configured deadline</li>
 *   <li><b>New slot validity:</b> New slot must be available and within booking window</li>
 * </ul>
 *
 * <h2>Configuration</h2>
 * <ul>
 *   <li>{@code appointments.staff-reschedule-min-lead-time-minutes} - Minimum lead time (default: 0)</li>
 *   <li>{@code appointments.reschedule-min-advance-minutes} - Minimum advance for new slot (default: 0)</li>
 *   <li>{@code appointments.max-future-booking-days} - Maximum days ahead for new slot (default: 7)</li>
 * </ul>
 *
 * <h2>Workflow</h2>
 * <ol>
 *   <li>Validate appointment exists and is reschedulable</li>
 *   <li>Validate new slot is available and within constraints</li>
 *   <li>Save reschedule history record</li>
 *   <li>Release old slot → Book new slot</li>
 *   <li>Update appointment with new slot details</li>
 *   <li>Trigger post-commit notification event</li>
 * </ol>
 *
 * @see ApptRescheduleEntity
 * @see ApptRescheduledEventService
 */
@Service
@RequiredArgsConstructor
@Validated
public class RescheduleApptService {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptRescheduleRepo rescheduleHistoryRepo;
    private final StaffAccessService staffAccessService;
    private final ApptSlotMgmtHelper apptSlotMgmtHelper;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptConfigHelper apptConfigHelper;
    private final ApptHelper apptHelper;
    private final AppMessageSource ms;
    private final DateTimeUtils dateTimeUtils;
    private final ApptRescheduledEventService apptRescheduledEventService;

    /**
     * Reschedules an appointment to a new time slot.
     * Uses READ_COMMITTED isolation to prevent dirty reads during slot validation.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails rescheduleAppt(@NotNull CurrentActor actor, @NotNull Long apptId, @Valid RescheduleApptReq req) {
        // Check permissions
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_RESCHEDULE);
        }

        // Trim string fields
        StringTrimmer.trimAllStringsToNull(req);

        // Execute reschedule logic
        var resEither = doRescheduleAppt(actor, apptId, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MApptMgmt.reschedule_appt_failed_title), resEither.getError());
        }
        return resEither.getValue();
    }

    private ResEither<HttpError, ApptDetails> doRescheduleAppt(CurrentActor actor, Long apptId, RescheduleApptReq req) {
        LocalDateTime now = LocalDateTime.now();

        // Fetch appointment
        var apptEntity = apptRepo.findByFacilityIdAndApptId(actor.getFacilityId(), apptId).orElse(null);
        if (apptEntity == null) {
            return ResEither.error(HttpError.notFound(ms.get(MApptMgmt.reschedule_appt_not_found_detail)));
        }

        // Validate reschedulable status
        HttpError statusError = validateReschedulableStatus(apptEntity);
        if (statusError != null) {
            return ResEither.error(statusError);
        }

        // Check reschedule window
        HttpError windowError = checkRescheduleWindow(actor.getFacilityId(), apptEntity, now);
        if (windowError != null) {
            return ResEither.error(windowError);
        }

        // Prevent rescheduling to same slot
        if (apptEntity.getSlotId().equals(req.getNewSlotId())) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_same_slot_detail)));
        }

        // Validate and lock new slot
        var slotEither = apptSlotMgmtHelper.validateAndLockSlot(actor.getFacilityId(), req.getNewSlotId(), now, true);
        if (slotEither.isError()) {
            return ResEither.error(slotEither.getError());
        }
        DoctorSlotEntity newSlot = slotEither.getValue();

        // Validate doctor is active
        var doctorEither = apptHelper.getActiveDoctor(actor.getFacilityId(), newSlot.getDoctorId());
        if (doctorEither.isError()) {
            return ResEither.error(doctorEither.getError());
        }

        // Validate patient is active
        var patientEither = apptHelper.getActivePatientOrThrow(actor.getFacilityId(), apptEntity.getPatientId());
        if (patientEither.isError()) {
            return ResEither.error(patientEither.getError());
        }

        // Check patient overlap (excluding current appointment)
        var overlappingAppt = apptSlotMgmtHelper.checkPatientOverlap(apptEntity.getPatientId(), newSlot.getStartsAt(), newSlot.getEndsAt(), apptEntity.getApptId());
        if (overlappingAppt != null) {
            String formattedStart = dateTimeUtils.fmtDateTime(overlappingAppt.getStartsAt());
            String formattedEnd = dateTimeUtils.fmtTime(overlappingAppt.getEndsAt());
            return ResEither.error(HttpError.conflict(ms.get(MApptMgmt.common_patient_overlap_detail, formattedStart, formattedEnd)));
        }

        // Get old slot for release
        DoctorSlotEntity oldSlot = doctorSlotRepo.findById(apptEntity.getSlotId()).orElseThrow(() -> new DataInConsistentException("Old slot not found for slotId: " + apptEntity.getSlotId()));

        // Save reschedule history before updating
        saveApptReschedule(apptEntity, newSlot, req.getRescheduleReason(), actor.getId());

        // Release old slot and book new slot
        apptSlotMgmtHelper.releaseSlot(oldSlot, actor.getId());
        apptSlotMgmtHelper.bookSlot(newSlot, actor.getId());

        // Update appointment with new slot details
        updateApptWithNewSlot(apptEntity, newSlot, actor.getId());
        apptRepo.save(apptEntity);

        // Register post-commit event
        final Long rescheduleApptId = apptEntity.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptRescheduledEventService.handle(rescheduleApptId);
            }
        });

        return ResEither.value(apptDetailsHelper.buildApptDetails(apptEntity));
    }


    //#region Validation Helpers

    /**
     * Only TENTATIVE and CONFIRMED appointments can be rescheduled.
     */
    private HttpError validateReschedulableStatus(ApptEntity apptEntity) {
        if (ApptStatus.TENTATIVE.equals(apptEntity.getStatus()) || ApptStatus.CONFIRMED.equals(apptEntity.getStatus())) {
            return null;
        }
        return HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_invalid_status_detail));
    }

    /**
     * Staff must reschedule at least X minutes before appointment start.
     */
    private HttpError checkRescheduleWindow(Long facilityId, ApptEntity appt, LocalDateTime now) {
        int minLeadTimeMinutes = apptConfigHelper.getStaffRescheduleMinLeadTimeMinutes(facilityId);
        if (minLeadTimeMinutes <= 0) {
            return null;
        }

        LocalDateTime latestRescheduleTime = appt.getStartsAt().minusMinutes(minLeadTimeMinutes);
        if (now.isAfter(latestRescheduleTime)) {
            return HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_outside_window_detail, minLeadTimeMinutes));
        }

        return null;
    }

    //#endregion


    //#region Entity Helpers

    private void updateApptWithNewSlot(ApptEntity appt, DoctorSlotEntity newSlot, Long updatedBy) {
        appt.setSlotId(newSlot.getSlotId());
        appt.setDoctorId(newSlot.getDoctorId());
        appt.setApptDate(newSlot.getStartsAt().toLocalDate());
        appt.setStartsAt(newSlot.getStartsAt());
        appt.setEndsAt(newSlot.getEndsAt());
        appt.setUpdatedBy(updatedBy);
    }

    private void saveApptReschedule(ApptEntity appt, DoctorSlotEntity newSlot, String rescheduleReason, Long rescheduledByStaffId) {
        var history = new ApptRescheduleEntity();
        history.setApptId(appt.getApptId());

        // Previous slot details
        history.setPrevSlotId(appt.getSlotId());
        history.setPrevStartsAt(appt.getStartsAt());
        history.setPrevEndsAt(appt.getEndsAt());
        history.setPrevDoctorId(appt.getDoctorId());

        // New slot details
        history.setNewSlotId(newSlot.getSlotId());
        history.setNewStartsAt(newSlot.getStartsAt());
        history.setNewEndsAt(newSlot.getEndsAt());
        history.setNewDoctorId(newSlot.getDoctorId());

        // Metadata
        history.setRescheduleReason(rescheduleReason);
        history.setRescheduledBy(rescheduledByStaffId);

        rescheduleHistoryRepo.save(history);
    }

    //#endregion
}
