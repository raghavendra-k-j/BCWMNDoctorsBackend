package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfig;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptRescheduledNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.RescheduleApptReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.UserContactInfo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRescheduleRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.NamedLockService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityEntity;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.BranchHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.services.FacilityHelper;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.handler.NotificationMessageHandler;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.use_case.NotificationUseCase;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * Service for handling appointment rescheduling by staff and patients.
 * Code Review: COMPLETED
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
    private final AppSlotBookingHelper appSlotBookingHelper;
    private final ApptDtoBuilder apptDtoBuilder;
    private final ApptConfigHelper apptConfigHelper;
    private final AppMessageSource ms;
    private final DateTimeUtils dateTimeUtils;
    private final StaffHelperService staffHelperService;
    private final PatientHelperService patientHelperService;
    private final FacilityHelper facilityHelper;
    private final BranchHelperService branchHelperService;
    private final NamedLockService namedLockService;
    private final EntityManager entityManager;
    private final AuditHelperService auditHelperService;
    private final ApptConfirmationHelper apptConfirmationHelper;
    private final ApptHelper apptHelper;

    @Qualifier(ApptThreadConfig.APPT_UPDATED_EVENT_EXECUTOR)
    private final Executor apptUpdatedEventExecutor;

    private final NotificationMessageHandler notificationMessageHandler;
    private final ApptMessageDataMapper apptMessageDataMapper;
    private final ApptNotificationSender notificationSender;


    /**
     * Reschedules an appointment to a new time slot.
     * Uses READ_COMMITTED isolation to prevent dirty reads during slot validation.
     * Code Review: COMPLETED
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails rescheduleAppt(@NotNull CurrentActor actor, @NotNull Long apptId, @Valid RescheduleApptReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        LocalDateTime now = LocalDateTime.now();

        // Fetch appointment
        ApptEntity apptEntity = apptRepo.findByFacilityIdAndApptId(actor.getFacilityId(), apptId).orElse(null);
        if (apptEntity == null) {
            throw failRescheduleAppt(HttpError.notFound(ms.get(MApptMgmt.reschedule_appt_not_found_detail)));
        }

        // Check permissions and validate patient ownership
        apptHelper.checkPermissionForActor(
                actor, apptEntity.getApptId(), Permissions.ONLINE_APPOINTMENTS_RESCHEDULE,
                ms.get(MApptMgmt.reschedule_appt_failed_title));

        // Prevent rescheduling to same slot
        if (apptEntity.getSlotId().equals(req.getNewSlotId())) {
            throw failRescheduleAppt(HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_same_slot_detail)));
        }

        // Acquire locks to prevent concurrent modifications (Cancel/Confirm) and overlapping bookings
        // Order: Patient booking → Appt Lifecycle to prevent deadlocks
        namedLockService.lock(String.format(ApptKeys.LOCK_APPT_BOOKING_PATIENT_KEY_PATTERN, apptEntity.getPatientId()));
        namedLockService.lock(String.format(ApptKeys.LOCK_APPT_LIFECYCLE_KEY_PATTERN, apptEntity.getApptId()));

        // Refresh appointment entity to get latest state after acquiring locks
        entityManager.refresh(apptEntity);

        // Validate reschedulable status
        HttpError statusError = validateApptIsReschedulable(apptEntity, now);
        if (statusError != null) {
            throw failRescheduleAppt(statusError);
        }

        // Check reschedule window
        HttpError windowError = checkRescheduleWindow(actor.getFacilityId(), actor.getType(), apptEntity, now);
        if (windowError != null) {
            throw failRescheduleAppt(windowError);
        }

        // Validate and acquire new slot and entities
        RescheduleContext rescheduleContext = resolveRescheduleContext(actor, apptEntity, req, now);

        // Fetch facility and branch
        FacilityEntity facilityEntity = facilityHelper.fetchAndAssertFacilityActive(actor.getFacilityId(), ms.get(MApptMgmt.reschedule_appt_failed_title));
        BranchEntity branchEntity = apptEntity.getBranchId() != null ?
                branchHelperService.fetchAndAssertBranchActive(actor.getFacilityId(), apptEntity.getBranchId(), ms.get(MApptMgmt.reschedule_appt_failed_title))
                : null;

        // Fetch meeting context if present
        RescheduleMeetingContext meetingContext = fetchMeetingContextIfPresent(apptEntity.getApptId(), apptEntity.getStatus(), apptEntity.getConsultationMode());

        // Save reschedule history before updating
        saveApptRescheduleHistory(apptEntity,
                rescheduleContext.newSlot(), req.getRescheduleReason(),
                actor.getType(), actor.getActorId()
        );

        // Release old slot and book new slot
        appSlotBookingHelper.releaseSlot(rescheduleContext.oldSlot(), apptId, now, actor.getType(), actor.getActorId());
        ApptStatus apptStatus = apptEntity.getStatus();
        if (ApptStatus.TENTATIVE.equals(apptStatus)) {
            appSlotBookingHelper.holdSlot(
                    rescheduleContext.newSlot(),
                    apptEntity.getHoldExpiresAt(),
                    apptId,
                    now,
                    actor.getType(),
                    actor.getActorId()
            );
        } else if (ApptStatus.CONFIRMED.equals(apptStatus)) {
            appSlotBookingHelper.bookSlot(
                    rescheduleContext.newSlot(),
                    apptId,
                    now,
                    actor.getType(),
                    actor.getActorId()
            );
        }

        // Update appointment with new slot details and audit
        ApptEntity oldApptEntity = apptEntity.clone();
        updateApptWithNewSlot(apptEntity, rescheduleContext.newSlot(), now, actor.getType(), actor.getActorId());
        apptRepo.save(apptEntity);
        auditHelperService.auditUpdates(apptEntity, oldApptEntity, actor.getType(), actor.getActorId());

        // Update doctor participant if doctor changed (for ONLINE appointments only)
        updateDoctorParticipantIfNeeded(
                apptEntity,
                rescheduleContext.oldStaff(), rescheduleContext.newStaff(),
                now, actor.getType(), actor.getActorId()
        );

        // Build event Dto with all fetched data
        final ApptRescheduledEventDto eventDto = new ApptRescheduledEventDto(
                apptEntity,
                rescheduleContext.oldSlot(), rescheduleContext.newSlot(),
                rescheduleContext.oldStaff(), rescheduleContext.newStaff(),
                rescheduleContext.patient(),
                branchEntity, facilityEntity,
                meetingContext,
                actor.getType(), actor.getActorId()
        );

        // Register post-commit callback for sending notifications
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptUpdatedEventExecutor.execute(() -> handleApptRescheduledEvent(eventDto));
            }
        });

        return apptDtoBuilder.buildApptDetails(apptEntity, actor);
    }


    //#region Validation Helpers

    /**
     * Only TENTATIVE and CONFIRMED appointments can be rescheduled.
     * If TENTATIVE, the hold must not have expired.
     * Code Review: COMPLETED
     */
    private HttpError validateApptIsReschedulable(ApptEntity apptEntity, LocalDateTime now) {
        if (ApptStatus.CONFIRMED.equals(apptEntity.getStatus())) {
            return null;
        }
        if (ApptStatus.TENTATIVE.equals(apptEntity.getStatus())) {
            LocalDateTime slotHoldExpiresAt = apptEntity.getHoldExpiresAt();
            if (slotHoldExpiresAt == null) {
                throw new DataIntegrityException("Tentative appointment with id " + apptEntity.getApptId() + " has null holdExpiresAt.");
            }
            if (now.isBefore(slotHoldExpiresAt)) {
                return null;
            }
            return HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_tentative_expired_detail));
        }

        return HttpError.badRequest(ms.get(MApptMgmt.reschedule_appt_invalid_status_detail));
    }

    /**
     * Actor must reschedule with appropriate lead time based on actor type.
     * Code Review: COMPLETED
     */
    private HttpError checkRescheduleWindow(Long facilityId, UserType actorType, ApptEntity appt, LocalDateTime now) {
        int minLeadTimeMinutes = actorType.isStaff() ? apptConfigHelper.getStaffRescheduleMinLeadTimeMinutes(facilityId) : apptConfigHelper.getPatientRescheduleMinLeadTimeMinutes(facilityId);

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
     * Resolves and validates the reschedule context including old slot, new slot, and related entities.
     * Code Review: COMPLETED
     */
    private RescheduleContext resolveRescheduleContext(CurrentActor actor, ApptEntity apptEntity, RescheduleApptReq req, LocalDateTime now) {
        // Get old slot for release
        DoctorSlotEntity oldSlot = doctorSlotRepo.findById(apptEntity.getSlotId()).orElseThrow(() -> new DataIntegrityException("Old slot not found for slotId: " + apptEntity.getSlotId()));

        // Validate and lock new slot
        var slotEither = appSlotBookingHelper.fetchAndVerifyBookableSlot(actor.getFacilityId(), req.getNewSlotId(), now, true);
        if (slotEither.isError()) {
            throw failRescheduleAppt(slotEither.getError());
        }
        DoctorSlotEntity newSlot = slotEither.getValue();

        // Fetch old doctor (may not be active - they could have been deactivated after appointment was created)
        var oldDoctor = staffHelperService.fetchAndAssertDoctor(actor.getFacilityId(), oldSlot.getDoctorId(), ms.get(MApptMgmt.reschedule_appt_failed_title));
        var newDoctor = staffHelperService.fetchAndAssertDoctorActive(actor.getFacilityId(), newSlot.getDoctorId(), ms.get(MApptMgmt.reschedule_appt_failed_title));
        var patientEntity = patientHelperService.fetchAndAssertPatientActive(actor.getFacilityId(), apptEntity.getPatientId(), ms.get(MApptMgmt.reschedule_appt_failed_title));

        // Check patient overlap (excluding current appointment)
        var overlappingAppt = appSlotBookingHelper.findConflictingPatientAppt(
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

        return new RescheduleContext(oldSlot, newSlot, oldDoctor, newDoctor, patientEntity);
    }

    /**
     * Fetches meeting and participants if the appointment has an associated meeting.
     * Code Review: COMPLETED
     */
    private RescheduleMeetingContext fetchMeetingContextIfPresent(Long apptId, ApptStatus apptStatus, ConsultationMode consultationMode) {
        if (ConsultationMode.OFFLINE.equals(consultationMode)) {
            // No Meeting for Offline Consultation
            return null;
        }
        if (apptStatus != ApptStatus.CONFIRMED) {
            // If not confirmed, then no meeting has been created
            return null;
        }
        ApptMeetingEntity meeting = apptMeetingRepo.findByApptId(apptId).orElse(null);
        if (meeting == null) {
            throw new DataIntegrityException("Appointment with id " + apptId + " has ONLINE consultation mode but no associated meeting found.");
        }
        List<MeetingParticipantEntity> participants = meetingParticipantRepo.findAllByApptMeetingId(meeting.getApptMeetingId());
        return new RescheduleMeetingContext(meeting, participants);
    }

    //#endregion


    //#region Entity Helpers

    /**
     * Updates appointment entity with new slot details and audit fields.
     * Code Review: COMPLETED
     */
    private void updateApptWithNewSlot(
            ApptEntity appt, DoctorSlotEntity newSlot,
            LocalDateTime now, UserType actorType, String actorId
    ) {
        appt.setSlotId(newSlot.getSlotId());
        appt.setDoctorId(newSlot.getDoctorId());
        appt.setApptDate(newSlot.getStartsAt().toLocalDate());
        appt.setStartsAt(newSlot.getStartsAt());
        appt.setEndsAt(newSlot.getEndsAt());
        appt.setUpdatedAt(now);
        appt.setUpdatedBy(actorId);
        appt.setUpdatedByUserType(actorType);
    }

    /**
     * Saves reschedule history record with audit fields.
     * Code Review: COMPLETED
     */
    private void saveApptRescheduleHistory(
            ApptEntity apptEntity,
            DoctorSlotEntity newSlotEntity,
            String rescheduleReason,
            UserType actorType,
            String actorId
    ) {
        ApptRescheduleEntity rescheduleEntity = new ApptRescheduleEntity();
        rescheduleEntity.setApptId(apptEntity.getApptId());

        // Previous slot details
        rescheduleEntity.setPrevSlotId(apptEntity.getSlotId());
        rescheduleEntity.setPrevStartsAt(apptEntity.getStartsAt());
        rescheduleEntity.setPrevEndsAt(apptEntity.getEndsAt());
        rescheduleEntity.setPrevDoctorId(apptEntity.getDoctorId());

        // New slot details
        rescheduleEntity.setNewSlotId(newSlotEntity.getSlotId());
        rescheduleEntity.setNewStartsAt(newSlotEntity.getStartsAt());
        rescheduleEntity.setNewEndsAt(newSlotEntity.getEndsAt());
        rescheduleEntity.setNewDoctorId(newSlotEntity.getDoctorId());

        // Metadata
        rescheduleEntity.setRescheduleReason(rescheduleReason);
        rescheduleEntity.setRescheduledBy(actorId);
        rescheduleEntity.setRescheduledByUserType(actorType);

        rescheduleHistoryRepo.save(rescheduleEntity);
    }

    //#endregion


    //#region Meeting Participant Update

    /**
     * Updates meeting participant for new doctor when doctor changes.
     * Deletes old doctor participant and creates new one.
     * Only applicable for ONLINE appointments with existing meeting.
     * Code Review: COMPLETED
     */
    private void updateDoctorParticipantIfNeeded(
            ApptEntity apptEntity,
            StaffEntity oldDoctor,
            StaffEntity newDoctor,
            LocalDateTime now,
            UserType actorType,
            String actorId
    ) {
        // Skip update if: Doctor is same OR Not Online OR No Meeting exists
        if (oldDoctor.getStaffId().equals(newDoctor.getStaffId())
                || !ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode())
                || apptEntity.getMeetingId() == null) {
            return;
        }
        // Find old doctor's participant
        MeetingParticipantEntity oldParticipant = meetingParticipantRepo
                .findByApptMeetingIdAndUserType(apptEntity.getMeetingId(), UserType.STAFF).orElse(null);

        if (oldParticipant == null) {
            log.warn("No staff participant found for meetingId: {} during reschedule", apptEntity.getMeetingId());
            return;
        }

        // Delete old participant and audit
        meetingParticipantRepo.delete(oldParticipant);
        auditHelperService.auditDelete(oldParticipant, actorType, actorId);

        // Create new participant for new doctor using shared helper
        MeetingParticipantEntity newParticipant = apptConfirmationHelper.createMeetingParticipant(
                apptEntity.getMeetingId(), UserType.STAFF, newDoctor.getStaffIdString(), now
        );
        meetingParticipantRepo.save(newParticipant);
    }

    //#endregion


    //#region Post-Commit Event Handling

    /**
     * Handles post-commit tasks for rescheduled appointments.
     * Sends email notifications to patient and doctors.
     * Code Review: COMPLETED
     */
    private void handleApptRescheduledEvent(ApptRescheduledEventDto eventDto) {
        try {
            var apptEntity = eventDto.apptEntity();
            var patient = eventDto.patient();
            var newStaff = eventDto.newStaff();
            var oldStaff = eventDto.oldStaff();
            var oldSlot = eventDto.oldSlot();
            var newSlot = eventDto.newSlot();
            var facility = eventDto.facility();
            var branch = eventDto.branch();

            // Build notification DTO and send email notifications
            ApptRescheduledNotificationDto notificationDto = buildRescheduledNotificationDto(
                    apptEntity, patient, newStaff, oldStaff, oldSlot, newSlot, facility, branch
            );
            if (notificationDto != null) {
                notificationSender.sendRescheduledNotification(notificationDto);
            }

            // Send SMS/WhatsApp notification (legacy) - only for confirmed appointments
            if (ApptStatus.CONFIRMED.equals(apptEntity.getStatus())) {
                ApptMessageData apptMessageData = apptMessageDataMapper.reScheduleAppointment(
                        apptEntity, patient, oldStaff, newStaff, oldSlot, newSlot
                );
                notificationMessageHandler.triggerNotification(
                        apptMessageData, NotificationUseCase.AppointmentReschedule,
                        patient.getPhone(), patient.getWhatsappNo()
                );
            }

            log.debug("Handled appointment rescheduled event for apptId: {}", apptEntity.getApptId());
        } catch (Exception e) {
            log.error("Failed to handle appointment rescheduled event for apptId: {}",
                    eventDto.apptEntity().getApptId(), e);
        }
    }

    /**
     * Builds ApptRescheduledNotificationDto from the event data.
     */
    private ApptRescheduledNotificationDto buildRescheduledNotificationDto(
            ApptEntity appt,
            PatientEntity patient,
            StaffEntity newStaff,
            StaffEntity oldStaff,
            DoctorSlotEntity oldSlot,
            DoctorSlotEntity newSlot,
            FacilityEntity facility,
            BranchEntity branch
    ) {
        if (appt == null || patient == null || newStaff == null || oldStaff == null || facility == null) {
            return null;
        }

        UserContactInfo patientContactInfo = new UserContactInfo(
                patient.getEmail(),
                patient.getPhone(),
                patient.getResolvedWhatsappNo()
        );

        String branchAddress = null;
        if (branch != null) {
            branchAddress = String.format("%s, %s - %s",
                    branch.getAddressLine1(),
                    branch.getCity(),
                    branch.getPincode());
        }

        return new ApptRescheduledNotificationDto(
                appt.getApptId(),
                newSlot.getStartsAt(),
                newSlot.getEndsAt(),
                appt.getHoldExpiresAt(),
                appt.getIsFreeAppointment(),
                appt.getTotalAmount(),
                appt.getConsultationMode(),
                facility.getFacilityId(),
                facility.getName(),
                facility.getContactNumber(),
                facility.getEmail(),
                branch != null ? branch.getBranchId() : null,
                branch != null ? branch.getName() : null,
                branchAddress,
                branch != null ? branch.getContactNumber() : null,
                newStaff.getStaffId(),
                newStaff.getFullName(),
                newStaff.getEmail(),
                patient.getPatientId(),
                patient.getName(),
                patientContactInfo,
                null, // paymentId - not needed for reschedule notification
                oldSlot.getStartsAt(),
                oldSlot.getEndsAt(),
                oldStaff.getFullName(),
                oldStaff.getEmail(),
                null // rescheduleReason - can be added if needed
        );
    }

    //#endregion


    //#region Error Helper

    /**
     * Helper method to wrap HttpError into an HttpException with a standardized title.
     * Code Review: COMPLETED
     */
    private HttpException failRescheduleAppt(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.reschedule_appt_failed_title), error);
    }

    //#endregion


    //#region Inner Records

    /**
     * Context record holding validated slots, doctors, and patient entities.
     * Code Review: COMPLETED
     */
    private record RescheduleContext(
            DoctorSlotEntity oldSlot,
            DoctorSlotEntity newSlot, StaffEntity oldStaff,
            StaffEntity newStaff, PatientEntity patient
    ) {
    }

    /**
     * Context record holding meeting and participants if present.
     * Code Review: COMPLETED
     */
    private record RescheduleMeetingContext(
            ApptMeetingEntity meeting,
            List<MeetingParticipantEntity> participants) {
    }

    /**
     * Dto record containing all entities needed for appointment reschedule event.
     * Code Review: COMPLETED
     */
    private record ApptRescheduledEventDto(
            ApptEntity apptEntity,
            DoctorSlotEntity oldSlot, DoctorSlotEntity newSlot,
            StaffEntity oldStaff, StaffEntity newStaff, PatientEntity patient,
            BranchEntity branch, FacilityEntity facility,
            RescheduleMeetingContext meetingContext,
            UserType actorType, String actorId
    ) {
    }

    //#endregion
}
