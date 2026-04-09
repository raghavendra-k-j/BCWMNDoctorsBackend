package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.persistence.EntityManager;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.AppApptConfig;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfiguration;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptVisitEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CompleteNotAllowedInThisStatusException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.KeyParticipantsNotJoinedException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.PatientNotJoinedForVisitLinkException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.VisitAlreadyLinkedException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.VisitNotExistsException;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.services.ApptNotificationDtoMapper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptVisitRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.DoctorRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitInternalCategory;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.ExecutorService;

/**
 * API for completing appointments
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class CompleteApptApi {

    private final ApptHelper apptHelper;
    private final ApptRepo apptRepo;
    private final ApptVisitRepo apptVisitRepo;
    private final AuditHelperService auditHelperService;
    private final ApptMeetingHelper apptMeetingHelper;
    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;
    private final DoctorRepo doctorRepo;
    private final NotificationSender notificationSender;
    private final ApptNotificationDtoMapper notificationDtoMapper;
    private final EntityManager entityManager;
    private final AppApptConfig appApptConfig;
    private final AppMessageSource ms;

    @Qualifier(ApptThreadConfiguration.APPT_NOTIFICATION_EXECUTOR)
    private final ExecutorService notificationExecutor;

    //#region Main Entry Point

    @SuppressWarnings("UnusedReturnValue")
    @Transactional(propagation = Propagation.MANDATORY, isolation = Isolation.READ_COMMITTED)
    public ApptEntity completeInExistingTxn(
            @NotNull Long apptId,
            @NotNull Long facilityId,
            @NotNull UserType actorType,
            @NotNull String actorId,
            @NotNull String errorTitle,
            Long visitId,
            VisitInternalCategory visitInternalCategory,
            String patientId
    ) throws CompleteNotAllowedInThisStatusException, VisitAlreadyLinkedException, VisitNotExistsException, KeyParticipantsNotJoinedException {
        return completeInternal(apptId, facilityId, actorType, actorId, errorTitle, visitId, visitInternalCategory, patientId);
    }


    @Transactional(propagation = Propagation.MANDATORY, isolation = Isolation.READ_COMMITTED)
    public void validateVisitLinkAllowedInExistingTxn(
            @NotNull Long apptId,
            @NotNull Long facilityId,
            @NotNull String errorTitle
    ) throws PatientNotJoinedForVisitLinkException {
        ApptEntity apptEntity = fetchLockedAppt(facilityId, apptId, errorTitle);
        validatePatientJoinedForVisitLink(apptEntity);
    }


    /**
     * Completes an appointment.
     * Code Review: COMPLETED
     */
    private ApptEntity completeInternal(
            @NotNull Long apptId,
            @NotNull Long facilityId,
            @NotNull UserType actorType,
            @NotNull String actorId,
            @NotNull String errorTitle,
            Long visitId,
            VisitInternalCategory visitInternalCategory,
            String patientId
    ) throws CompleteNotAllowedInThisStatusException, VisitAlreadyLinkedException, VisitNotExistsException, KeyParticipantsNotJoinedException {
        LocalDateTime now = LocalDateTime.now();

        // Fetch and lock appointment entity
        ApptEntity apptEntity = fetchLockedAppt(facilityId, apptId, errorTitle);

        // Resolve patientId from appointment if not provided by caller
        String resolvedPatientId = patientId != null ? patientId : apptEntity.getPatientId();

        // Handle visit validation and creation
        handleVisit(apptId, visitId, visitInternalCategory, actorId, resolvedPatientId);

        // Validate status
        validateCompletionAllowed(apptEntity);

        // Validate participants joined for online appointments
        validateParticipantsJoined(apptEntity);

        // Clone appointment entity for audit
        ApptEntity oldApptEntity = apptEntity.clone();

        // Update appointment status to completed
        apptEntity.setStatus(ApptStatus.COMPLETED);
        apptEntity.setCompletedAt(now);
        apptEntity.setCompletedById(actorId);
        apptEntity.setUpdatedAt(now);
        apptEntity.setUpdatedByUserType(actorType);
        apptEntity.setUpdatedBy(actorId);

        // Save updated appointment entity
        apptRepo.save(apptEntity);

        // Audit
        auditHelperService.auditUpdates(apptEntity, oldApptEntity, actorType, actorId);

        // Create final reference for lambda
        final ApptEntity finalApptEntity = apptEntity;

        // Post-commit: Send completion notification to patient
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationExecutor.execute(() -> {
                    try {
                        sendCompletionNotification(finalApptEntity);
                    } catch (Exception e) {
                        log.error("Failed to send completion notification for apptId: {}", finalApptEntity.getApptId(), e);
                    }
                });
            }
        });

        // If online consultation, handle meeting completion
        if (ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode()) && apptEntity.getMeetingId() != null) {
            boolean meetingStarted = apptMeetingHelper.isMeetingStarted(apptEntity.getMeetingId());

            // Always clear participant sessions
            apptMeetingHelper.clearAllParticipantSessions(apptEntity.getMeetingId(), now, actorType, actorId);

            // Only set meeting ended if it was actually started
            if (meetingStarted) {
                apptMeetingHelper.setMeetingEnded(apptEntity.getMeetingId(), now, actorType, actorId);
            }
        }

        return apptEntity;
    }

    //#endregion

    //#region Visit Handling

    /**
     * Handles visit validation and creation
     * Code Review: COMPLETED
     */
    private void handleVisit(
            Long apptId,
            Long visitId,
            VisitInternalCategory visitInternalCategory,
            String actorId,
            String patientId
    ) throws VisitAlreadyLinkedException, VisitNotExistsException {
        // Check if appointment already has a visit link
        Optional<ApptVisitEntity> existingApptVisit = apptVisitRepo.findByApptId(apptId);

        if (visitId != null) {
            // Caller wants to create/ensure a specific visit link

            // Validate: visitInternalCategory must be provided
            if (visitInternalCategory == null) {
                throw new IllegalArgumentException("visitInternalCategory is required when visitId is provided");
            }

            // Check if the visit is already linked to a different appointment (scoped by patient)
            Optional<ApptVisitEntity> visitLink = apptVisitRepo.findByPatientIdAndVisitIdAndVisitInternalCategory(patientId, visitId, visitInternalCategory);
            if (visitLink.isPresent() && !visitLink.get().getApptId().equals(apptId)) {
                throw new VisitAlreadyLinkedException(String.format("Visit ID %d is already linked to appointment %d. Cannot link to appointment %d", visitId, visitLink.get().getApptId(), apptId), visitId, visitLink.get().getApptId(), apptId);
            }

            // Check if appointment already has a different visit link
            if (existingApptVisit.isPresent() && !existingApptVisit.get().getVisitId().equals(visitId)) {
                throw new VisitAlreadyLinkedException(String.format("Appointment %d already has visit link to visit ID %d. Cannot link to different visit ID %d", apptId, existingApptVisit.get().getVisitId(), visitId), visitId, existingApptVisit.get().getVisitId(), apptId);
            }

            // If no visit exists for this appointment, create the link
            if (existingApptVisit.isEmpty()) {
                ApptVisitEntity apptVisit = new ApptVisitEntity();
                apptVisit.setApptId(apptId);
                apptVisit.setPatientId(patientId);
                apptVisit.setVisitId(visitId);
                apptVisit.setVisitInternalCategory(visitInternalCategory);
                apptVisit.setCreatedBy(Long.parseLong(actorId));
                apptVisitRepo.save(apptVisit);
            }
        } else {
            // Caller wants to use existing visit link
            if (existingApptVisit.isEmpty()) {
                throw new VisitNotExistsException(String.format("No visit link exists for appointment %d. Please provide visitId to create a new link", apptId), apptId);
            }
        }
    }

    //#endregion

    //#region Validation Helpers

    /**
     * Validates if the appointment can be completed.
     * Code Review: COMPLETED
     */
    private void validateCompletionAllowed(ApptEntity apptEntity) throws CompleteNotAllowedInThisStatusException {
        ApptStatus status = apptEntity.getStatus();

        // Check if already completed
        if (ApptStatus.COMPLETED.equals(status)) {
            throw new CompleteNotAllowedInThisStatusException("Appointment is already completed", status);
        }

        // Only confirmed appointments can be completed
        if (!ApptStatus.CONFIRMED.equals(status)) {
            throw new CompleteNotAllowedInThisStatusException(String.format("Cannot complete appointment with status: %s. Only CONFIRMED appointments can be completed", status), status);
        }
    }

    /**
     * Validates that key participants have joined for online appointments.
     * Code Review: COMPLETED
     */
    private void validateParticipantsJoined(ApptEntity apptEntity)
            throws KeyParticipantsNotJoinedException {

        // Only validate for ONLINE consultations
        if (!ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode())) {
            return;
        }

        // Skip if no meeting exists
        if (apptEntity.getMeetingId() == null) {
            return;
        }

        // Check if config is enabled (for testing purposes)
        if (!appApptConfig.isRequireParticipantsJoined()) {
            return;
        }

        // Check participant attendance
        boolean isDoctorAttended = apptMeetingHelper.isDoctorAttended(apptEntity.getApptId());
        boolean isPatientAttended = apptMeetingHelper.isPatientAttended(apptEntity.getApptId());

        // If doctor not attended or patient not attended, throw exception
        if (!isDoctorAttended || !isPatientAttended) {
            String message = buildParticipantsNotJoinedMessage(isDoctorAttended, isPatientAttended);
            throw new KeyParticipantsNotJoinedException(message, isDoctorAttended, isPatientAttended);
        }
    }

    /**
     * Builds a descriptive error message.
     * Code Review: COMPLETED
     */
    private String buildParticipantsNotJoinedMessage(boolean isDoctorAttended, boolean isPatientAttended) {
        if (!isDoctorAttended && !isPatientAttended) {
            return ms.get(MApptMgmt.complete_appt_none_joined_detail);
        } else if (!isDoctorAttended) {
            return ms.get(MApptMgmt.complete_appt_doctor_not_joined_detail);
        } else {
            return ms.get(MApptMgmt.complete_appt_patient_not_joined_detail);
        }
    }

    private ApptEntity fetchLockedAppt(
            @NotNull Long facilityId,
            @NotNull Long apptId,
            @NotNull String errorTitle
    ) {
        ApptEntity apptEntity = apptHelper.fetchAndAssertApptByFacilityIdAndApptId(facilityId, apptId, errorTitle);
        apptHelper.lockApptLifecycle(apptId);
        entityManager.refresh(apptEntity);
        return apptEntity;
    }

    private void validatePatientJoinedForVisitLink(ApptEntity apptEntity)
            throws PatientNotJoinedForVisitLinkException {
        if (!ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode())
                || apptEntity.getMeetingId() == null
                || !appApptConfig.isRestrictSavingVisitIfPatientNotJoined()) {
            return;
        }

        if (!apptMeetingHelper.isPatientAttended(apptEntity.getApptId())) {
            throw new PatientNotJoinedForVisitLinkException(
                    ms.get(MApptMgmt.visit_link_patient_not_joined_detail)
            );
        }
    }

    //#endregion

    //#region Post-Commit Event Handling

    /**
     * Sends appointment completion email notification to the patient.
     * Code Review: COMPLETED
     */
    private void sendCompletionNotification(ApptEntity appt) {
        PatientEntity patient = patientRepo.findById(appt.getPatientId()).orElseThrow();
        StaffEntity staff = staffRepo.findById(appt.getDoctorId()).orElseThrow();
        DoctorEntity doctorEntity = doctorRepo.findById(appt.getDoctorId()).orElseThrow();
        sendEmailNotification(appt, patient, staff, doctorEntity);
    }

    /**
     * Send email notification for appointment completion.
     */
    private void sendEmailNotification(
            ApptEntity appt,
            PatientEntity patient,
            StaffEntity staff,
            DoctorEntity doctor
    ) {
        var baseNotificationDto = notificationDtoMapper.buildBaseDto(appt, patient, staff, doctor, null, null);
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail(patient.getEmail());
        notificationSender.sendNotification(MessageTemplateKeys.APPT_COMPLETED_PATIENT, recipient, baseNotificationDto);
    }
    //#endregion
}