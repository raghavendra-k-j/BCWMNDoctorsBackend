package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RescheduleApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRescheduleRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.BranchHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityHelper;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for handling appointment rescheduling by staff and patients.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class RescheduleApptService {

    private final ApptRepo apptRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final ApptRescheduleRepo rescheduleHistoryRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final StaffAccessService staffAccessService;
    private final AppSlotBookingHelper appSlotBookingHelper;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptConfigHelper apptConfigHelper;
    private final AppMessageSource ms;
    private final DateTimeUtils dateTimeUtils;
    private final ApptNotificationSender apptNotificationSender;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final FacilityHelper facilityHelper;
    private final BranchHelperService branchHelperService;


    //#region Public Entry Point

    /**
     * Reschedules an appointment to a new time slot.
     * Uses READ_COMMITTED isolation to prevent dirty reads during slot validation.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails rescheduleAppt(@NotNull CurrentActor actor, @NotNull Long apptId, @Valid RescheduleApptReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Access validation
        validateAccessAndPermissions(actor);

        // Fetch appointment
        ApptEntity apptEntity = apptRepo.findByFacilityIdAndApptId(actor.getFacilityId(), apptId).orElse(null);
        if (apptEntity == null) {
            throw failRescheduleAppt(HttpError.notFound(ms.get(MApptMgmt.reschedule_appt_not_found_detail)));
        }

        // Validate reschedulable status
        HttpError statusError = validateReschedulableStatus(apptEntity);
        if (statusError != null) {
            throw failRescheduleAppt(statusError);
        }

        // Validate patient ownership for patient actors
        if (actor.getType().isPatient() && !apptEntity.getPatientId().equals(actor.getId())) {
            throw failRescheduleAppt(HttpError.forbidden(ms.get(MApptMgmt.reschedule_appt_self_reschedule_patient_mismatch_detail)));
        }

        // Check reschedule window
        LocalDateTime now = LocalDateTime.now();
        HttpError windowError = checkRescheduleWindow(actor.getFacilityId(), actor.getType(), apptEntity, now);
        if (windowError != null) {
            throw failRescheduleAppt(windowError);
        }

        // Prevent rescheduling to same slot
        if (apptEntity.getSlotId().equals(req.getNewSlotId())) {
            throw failRescheduleAppt(HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_same_slot_detail)));
        }

        // Validate and acquire new slot and entities
        RescheduleDto rescheduleDto = validateSlotAndEntities(actor, apptEntity, req, now);

        // Fetch facility and branch (fetch-once pattern)
        FacilityEntity facilityEntity = facilityHelper.getActiveFacilityOrThrow(actor.getFacilityId());
        BranchEntity branchEntity = apptEntity.getBranchId() != null
                ? branchHelperService.getActiveBranchOrThrow(actor.getFacilityId(), apptEntity.getBranchId())
                : null;

        // Fetch meeting and participants if present
        MeetingDto meetingDto = fetchMeetingIfPresent(apptEntity.getApptId());

        // Save reschedule history before updating
        saveApptReschedule(apptEntity, rescheduleDto.newSlot(), req.getRescheduleReason(), actor.getId(), actor.getType());

        // Release old slot and book new slot
        appSlotBookingHelper.releaseSlot(rescheduleDto.oldSlot(), actor.getId(), actor.getType());
        appSlotBookingHelper.bookSlot(rescheduleDto.newSlot(), actor.getId(), actor.getType());

        // Update appointment with new slot details
        updateApptWithNewSlot(apptEntity, rescheduleDto.newSlot(), actor.getId(), actor.getType());
        apptRepo.save(apptEntity);

        // Build event dto with all fetched data
        final ApptRescheduledEventDto eventDto = new ApptRescheduledEventDto(
                actor,
                rescheduleDto.oldSlot(),
                rescheduleDto.newSlot(),
                rescheduleDto.oldStaff(),
                rescheduleDto.newStaff(),
                rescheduleDto.patient(),
                branchEntity,
                facilityEntity,
                meetingDto
        );

        // Register post-commit callback for sending notifications
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                handleApptRescheduledEvent(apptEntity.getApptId(), eventDto);
            }
        });

        return apptDetailsHelper.buildApptDetails(apptEntity);
    }

    //#endregion


    //#region Authorization and Patient Resolution

    /**
     * Validates access permissions based on actor type.
     */
    private void validateAccessAndPermissions(CurrentActor actor) {
        if (actor.getType().isStaff()) {
            // Permission check for staff
            staffAccessService.checkPermission(actor.asStaff(), Permissions.ONLINE_APPOINTMENTS_RESCHEDULE);
            return;
        }

        if (actor.getType().isPatient()) {
            // Feature flag check for patient
            boolean selfRescheduleEnabled = apptConfigHelper.isPatientSelfRescheduleEnabled(actor.getFacilityId());
            if (!selfRescheduleEnabled) {
                throw failRescheduleAppt(HttpError.forbidden(ms.get(MApptMgmt.reschedule_appt_self_reschedule_disabled_detail)));
            }
            return;
        }

        // Unknown actor type
        throw new IllegalStateException("Unsupported actor type: " + actor.getType());
    }

    //#endregion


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
     * Actor must reschedule with appropriate lead time based on actor type.
     */
    private HttpError checkRescheduleWindow(Long facilityId, UserType actorType, ApptEntity appt, LocalDateTime now) {
        int minLeadTimeMinutes = actorType.isStaff()
                ? apptConfigHelper.getStaffRescheduleMinLeadTimeMinutes(facilityId)
                : apptConfigHelper.getPatientRescheduleMinLeadTimeMinutes(facilityId);

        // If min lead time is not set, allow rescheduling
        if (minLeadTimeMinutes <= 0) {
            return null;
        }

        LocalDateTime latestRescheduleTime = appt.getStartsAt().minusMinutes(minLeadTimeMinutes);
        if (now.isAfter(latestRescheduleTime)) {
            return HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_outside_window_detail, minLeadTimeMinutes));
        }

        return null;
    }

    /**
     * Validates and acquires old slot, new slot, and related entities.
     */
    private RescheduleDto validateSlotAndEntities(CurrentActor actor, ApptEntity apptEntity, RescheduleApptReq req, LocalDateTime now) {
        // Get old slot for release
        DoctorSlotEntity oldSlot = doctorSlotRepo.findById(apptEntity.getSlotId())
                .orElseThrow(() -> new DataInConsistentException("Old slot not found for slotId: " + apptEntity.getSlotId()));

        // Validate and lock new slot
        var slotEither = appSlotBookingHelper.validateAndLockSlot(actor.getFacilityId(), req.getNewSlotId(), now, true);
        if (slotEither.isError()) {
            throw failRescheduleAppt(slotEither.getError());
        }
        DoctorSlotEntity newSlot = slotEither.getValue();

        // Fetch old doctor (may not be active - they could have been deactivated after appointment was created)
        var oldDoctorEither = staffHelperService.getDoctor(actor.getFacilityId(), oldSlot.getDoctorId());
        if (oldDoctorEither.isError()) {
            throw failRescheduleAppt(oldDoctorEither.getError());
        }
        StaffEntity oldStaff = oldDoctorEither.getValue();

        // Validate new doctor is active
        var newDoctorEither = staffHelperService.getActiveDoctor(actor.getFacilityId(), newSlot.getDoctorId());
        if (newDoctorEither.isError()) {
            throw failRescheduleAppt(newDoctorEither.getError());
        }
        StaffEntity newStaff = newDoctorEither.getValue();

        // Validate patient is active
        var patientEither = patientHelperService.getActivePatient(actor.getFacilityId(), apptEntity.getPatientId());
        if (patientEither.isError()) {
            throw failRescheduleAppt(patientEither.getError());
        }
        PatientEntity patient = patientEither.getValue();

        // Check patient overlap (excluding current appointment)
        var overlappingAppt = appSlotBookingHelper.checkPatientOverlap(
                apptEntity.getPatientId(),
                newSlot.getStartsAt(),
                newSlot.getEndsAt(),
                apptEntity.getApptId()
        );
        if (overlappingAppt != null) {
            String formattedStart = dateTimeUtils.fmtDateTime(overlappingAppt.getStartsAt());
            String formattedEnd = dateTimeUtils.fmtTime(overlappingAppt.getEndsAt());
            throw failRescheduleAppt(HttpError.conflict(ms.get(MApptMgmt.common_patient_overlap_detail, formattedStart, formattedEnd)));
        }

        return new RescheduleDto(oldSlot, newSlot, oldStaff, newStaff, patient);
    }

    /**
     * Fetches meeting and participants if the appointment has an associated meeting.
     */
    private MeetingDto fetchMeetingIfPresent(Long apptId) {
        ApptMeetingEntity meeting = apptMeetingRepo.findByApptId(apptId).orElse(null);
        if (meeting == null) {
            return null;
        }

        List<MeetingParticipantEntity> participants = meetingParticipantRepo.findAllByApptMeetingId(meeting.getApptMeetingId());
        return new MeetingDto(meeting, participants);
    }

    //#endregion


    //#region Entity Helpers

    /**
     * Updates appointment entity with new slot details and audit fields.
     */
    private void updateApptWithNewSlot(ApptEntity appt, DoctorSlotEntity newSlot, Long updatedBy, UserType userType) {
        appt.setSlotId(newSlot.getSlotId());
        appt.setDoctorId(newSlot.getDoctorId());
        appt.setApptDate(newSlot.getStartsAt().toLocalDate());
        appt.setStartsAt(newSlot.getStartsAt());
        appt.setEndsAt(newSlot.getEndsAt());
        appt.setUpdatedBy(updatedBy);
        appt.setUpdatedByUserType(userType);
    }

    /**
     * Saves reschedule history record with audit fields.
     */
    private void saveApptReschedule(ApptEntity appt, DoctorSlotEntity newSlot, String rescheduleReason, Long rescheduledBy, UserType userType) {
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
        history.setRescheduledBy(rescheduledBy);
        history.setRescheduledByUserType(userType);

        rescheduleHistoryRepo.save(history);
    }

    //#endregion


    //#region Post-Commit Event Handling

    /**
     * Handles post-commit tasks for rescheduled appointments.
     * Logs event details and sends reschedule notification.
     */
    private void handleApptRescheduledEvent(Long apptId, ApptRescheduledEventDto eventDto) {
        apptNotificationSender.sendRescheduledNotification(apptId);
    }

    //#endregion


    //#region Error Helper

    /**
     * Helper method to wrap HttpError into an HttpException with a standardized title.
     */
    private HttpException failRescheduleAppt(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.reschedule_appt_failed_title), error);
    }

    //#endregion


    //#region Inner Records

    /**
     * Dto record holding validated slots, doctors, and patient entities.
     */
    private record RescheduleDto(
            DoctorSlotEntity oldSlot,
            DoctorSlotEntity newSlot,
            StaffEntity oldStaff,
            StaffEntity newStaff,
            PatientEntity patient
    ) {
    }

    /**
     * Dto record holding meeting and participants if present.
     */
    private record MeetingDto(
            ApptMeetingEntity meeting,
            List<MeetingParticipantEntity> participants
    ) {
    }

    /**
     * Dto record containing all entities needed for appointment reschedule event.
     */
    private record ApptRescheduledEventDto(
            CurrentActor actor,
            DoctorSlotEntity oldSlot,
            DoctorSlotEntity newSlot,
            StaffEntity oldStaff,
            StaffEntity newStaff,
            PatientEntity patient,
            BranchEntity branch,
            FacilityEntity facility,
            MeetingDto meetingDto
    ) {
    }

    //#endregion
}
