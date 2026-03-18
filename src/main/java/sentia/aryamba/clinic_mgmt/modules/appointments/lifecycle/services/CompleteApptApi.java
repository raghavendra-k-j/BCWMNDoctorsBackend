package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.persistence.EntityManager;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfiguration;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptVisitEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CompleteNotAllowedInThisStatusException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.VisitAlreadyLinkedException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.VisitNotExistsException;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.services.ApptNotificationDtoMapper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptVisitRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.entity.DoctorTimeslot;
import sentia.aryamba.clinic_mgmt.modules.doctor_availability.repository.DoctorTimeslotRepository;
import sentia.aryamba.clinic_mgmt.modules.notification.models.Channel;
import sentia.aryamba.clinic_mgmt.modules.notification.senders.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.SlotStatus;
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
    private final EmailSender emailSender;
    private final ApptNotificationDtoMapper notificationDtoMapper;
    private final ApptConfigHelper apptConfigHelper;
    private final EntityManager entityManager;

    @Qualifier(ApptThreadConfiguration.APPT_NOTIFICATION_EXECUTOR)
    private final ExecutorService notificationExecutor;
    private final DoctorTimeslotRepository doctorTimeslotRepository;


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
    ) throws CompleteNotAllowedInThisStatusException, VisitAlreadyLinkedException, VisitNotExistsException {
        return completeInternal(apptId, facilityId, actorType, actorId, errorTitle, visitId, visitInternalCategory, patientId);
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
    ) throws CompleteNotAllowedInThisStatusException, VisitAlreadyLinkedException, VisitNotExistsException {
        LocalDateTime now = LocalDateTime.now();

        // Fetch appointment entity
        ApptEntity apptEntity = apptHelper.fetchAndAssertApptByFacilityIdAndApptId(facilityId, apptId, errorTitle);

        // Lock appointment lifecycle
        apptHelper.lockApptLifecycle(apptId);

        // Refresh entity to ensure we have the latest state after acquiring lock
        entityManager.refresh(apptEntity);

        // Resolve patientId from appointment if not provided by caller
        String resolvedPatientId = patientId != null ? patientId : apptEntity.getPatientId();

        // Handle visit validation and creation
        handleVisit(apptId, visitId, visitInternalCategory, actorId, resolvedPatientId);

        // Validate status
        validateCompletionAllowed(apptEntity);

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

        updateCompletedStatusForSlots(apptEntity.getSlotId(),actorId,actorType);

        return apptEntity;
    }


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
     * Sends appointment completion email notification to the patient.
     * Code Review: COMPLETED
     */
    private void sendCompletionNotification(ApptEntity appt) {
        var channels = apptConfigHelper.getCompletedNotificationChannels(appt.getFacilityId());

        // Fetch patient, staff and doctor details for notification
        PatientEntity patient = patientRepo.findById(appt.getPatientId()).orElseThrow();
        StaffEntity staff = staffRepo.findById(appt.getDoctorId()).orElseThrow();
        DoctorEntity doctorEntity = doctorRepo.findById(appt.getDoctorId()).orElseThrow();

        // Build base notification DTO with common appointment details
        ApptBaseNotificationDto baseNotificationDto = notificationDtoMapper.buildBaseDto(appt, patient, staff, doctorEntity, null, null);

        // If enabled and patient has email, send completion email
        if (channels.contains(Channel.EMAIL) && StringUtils.isNotBlank(patient.getEmail())) {
            emailSender.sendEmailFromTemplate(patient.getEmail(), ApptTemplateKeys.EMAIL_APPT_COMPLETED_PATIENT, baseNotificationDto);
        }
    }


    private void updateCompletedStatusForSlots(Long slotId,String actorId,UserType actorType) {

        DoctorTimeslot doctorTimeslotOld;

        DoctorTimeslot doctorTimeslot = doctorTimeslotRepository.findByslotId(slotId);

        // Clone appointment entity for audit
       doctorTimeslotOld = doctorTimeslot.clone();

        LocalDateTime now = LocalDateTime.now();


        // Update appointment status to completed
        doctorTimeslot.setStatus("Completed");
        doctorTimeslot.setUpdatedAt(now);
        doctorTimeslot.setUpdatedByUserType(actorType);
//        doctorTimeslot.setUpdatedBy(actorId);

        // Save updated appointment entity
        doctorTimeslotRepository.save(doctorTimeslot);

        // Audit
        auditHelperService.auditUpdates(doctorTimeslot, doctorTimeslotOld, actorType, actorId);

    }
}