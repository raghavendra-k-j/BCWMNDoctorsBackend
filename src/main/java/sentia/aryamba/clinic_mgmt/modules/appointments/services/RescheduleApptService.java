package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRescheduleHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RescheduleApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRescheduleHistoryRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class RescheduleApptService {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptRescheduleHistoryRepo rescheduleHistoryRepo;
    private final StaffAccessService staffAccessService;
    private final ApptSlotValidationService slotValidationService;
    private final StaffHelperService staffHelperService;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptNotificationService apptNotificationService;
    private final ApptConfigHelper apptConfigHelper;
    private final AppMessageSource ms;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails rescheduleAppt(@NotNull CurrentStaff actor, @NotNull Long apptId, @Valid RescheduleApptReq req) {
        log.debug("Rescheduling appointment - apptId: {}, newSlotId: {}", apptId, req.getNewSlotId());

        // Permission check
        staffAccessService.checkPermission(actor, Permissions.ONLINE_APPOINTMENTS_RESCHEDULE);

        // Trim All Strings
        StringTrimmer.trimAllStringsToNull(req);

        // Perform reschedule logic
        var resEither = doRescheduleAppt(actor, apptId, req);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MApptMgmt.reschedule_appt_failed_title), resEither.getError());
        }
        return resEither.getValue();
    }

    private ResEither<HttpError, ApptDetails> doRescheduleAppt(CurrentStaff actor, Long apptId, RescheduleApptReq req) {
        // Fetch appointment by facilityId and apptId (ensures appointment belongs to same facility)
        var apptOpt = apptRepo.findByFacilityIdAndApptId(actor.getFacilityId(), apptId);
        if (apptOpt.isEmpty()) {
            log.debug("Appointment not found: {} in facility: {}", apptId, actor.getFacilityId());
            return ResEither.error(HttpError.notFound(ms.get(MApptMgmt.reschedule_appt_not_found)));
        }
        ApptEntity appt = apptOpt.get();

        // Validate appointment can be rescheduled (status check)
        if (!isReschedulable(appt)) {
            log.debug("Appointment {} cannot be rescheduled, status: {}", apptId, appt.getStatus());
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_invalid_status)));
        }

        // Check if within reschedulable window
        var windowCheck = checkRescheduleWindow(actor.getFacilityId(), appt);
        if (windowCheck.isError()) {
            return ResEither.error(windowCheck.getError());
        }

        // Validate not rescheduling to same slot
        if (appt.getSlotId().equals(req.getNewSlotId())) {
            log.debug("Cannot reschedule to same slot: {}", req.getNewSlotId());
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_same_slot)));
        }

        // Get old slot for release
        DoctorSlotEntity oldSlot = doctorSlotRepo.findById(appt.getSlotId()).orElse(null);

        // Validate and lock new slot
        var slotResult = slotValidationService.validateAndLockSlot(req.getNewSlotId(), actor.getFacilityId());
        if (slotResult.isError()) {
            return ResEither.error(slotResult.getError());
        }
        DoctorSlotEntity newSlot = slotResult.getValue();

        // Validate new slot's doctor is active (throws if not found or inactive)
        StaffEntity staffEntity = staffHelperService.findActiveByIdAndFacilityIdOrThrow(newSlot.getDoctorId(), actor.getFacilityId());

        // Check patient overlap (excluding current appointment)
        var overlapResult = slotValidationService.checkPatientOverlap(appt.getPatientId(), newSlot.getStartsAt(), newSlot.getEndsAt(), appt.getApptId());
        if (overlapResult.isError()) {
            ApptEntity conflictAppt = overlapResult.getError();
            log.debug("Patient {} has conflict with appt {} at {}", appt.getPatientId(), conflictAppt.getApptId(), conflictAppt.getStartsAt());
            return ResEither.error(HttpError.conflict(ms.get(MApptMgmt.create_appt_patient_overlap)));
        }

        // Save reschedule history BEFORE updating appointment
        saveRescheduleHistory(appt, newSlot, req.getRescheduleReason(), actor.getId());

        // Release old slot
        if (oldSlot != null) {
            slotValidationService.releaseSlot(oldSlot, actor.getId());
            log.debug("Released old slot: {}", oldSlot.getSlotId());
        }

        // Book new slot
        slotValidationService.bookSlot(newSlot, actor.getId());
        log.debug("Booked new slot: {}", newSlot.getSlotId());

        // Update appointment with new slot details
        appt.setSlotId(newSlot.getSlotId());
        appt.setDoctorId(newSlot.getDoctorId());
        appt.setApptDate(newSlot.getStartsAt().toLocalDate());
        appt.setStartsAt(newSlot.getStartsAt());
        appt.setEndsAt(newSlot.getEndsAt());
        appt.setUpdatedBy(actor.getId());
        apptRepo.save(appt);

        log.debug("Appointment {} rescheduled successfully to slot {}", appt.getApptId(), newSlot.getSlotId());

        // Register post-commit notification
        final Long notifyApptId = appt.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                log.debug("Transaction committed - sending reschedule notification for apptId: {}", notifyApptId);
                apptNotificationService.sendApptRescheduleNotification(notifyApptId);
            }
        });

        // Build and return appointment details
        var apptDetails = apptDetailsHelper.buildApptDetails(appt);
        return ResEither.value(apptDetails);
    }

    private boolean isReschedulable(ApptEntity appt) {
        // Only TENTATIVE and CONFIRMED appointments can be rescheduled
        return ApptStatus.TENTATIVE.equals(appt.getStatus()) || ApptStatus.CONFIRMED.equals(appt.getStatus());
    }

    private ResEither<HttpError, Void> checkRescheduleWindow(Long facilityId, ApptEntity appt) {
        // Get minimum lead time config
        int minLeadTimeMinutes = apptConfigHelper.getStaffRescheduleMinLeadTime(facilityId);

        if (minLeadTimeMinutes <= 0) {
            // No restriction configured
            return ResEither.value(null);
        }

        LocalDateTime apptStartTime = appt.getStartsAt();
        LocalDateTime earliestRescheduleTime = apptStartTime.minusMinutes(minLeadTimeMinutes);
        LocalDateTime now = LocalDateTime.now();

        if (now.isAfter(earliestRescheduleTime)) {
            log.debug("Appointment {} is outside reschedule window. Required: {} min before, Current time: {}, Appt time: {}", appt.getApptId(), minLeadTimeMinutes, now, apptStartTime);
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_outside_window, minLeadTimeMinutes)));
        }

        return ResEither.value(null);
    }

    private void saveRescheduleHistory(ApptEntity appt, DoctorSlotEntity newSlot, String rescheduleReason, Long rescheduledByStaffId) {
        var history = new ApptRescheduleHistoryEntity();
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
        log.debug("Saved reschedule history for apptId: {}", appt.getApptId());
    }
}
