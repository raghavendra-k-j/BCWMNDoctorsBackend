package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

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
import sentia.aryamba.clinic_mgmt.modules.appointments.config.ApptThreadConfiguration;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.services.ApptNotificationDtoMapper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.notification.config.MessageTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationRecipient;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationSender;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;

/**
 * API for expiring confirmed appointments that have passed their end time.
 * Used for tracking no-shows separately from cancellations.
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptExpirationApi {

    private final ApptHelper apptHelper;
    private final ApptRepo apptRepo;
    private final AuditHelperService auditHelperService;
    private final ApptMeetingHelper apptMeetingHelper;
    private final PatientHelperService patientHelperService;
    private final StaffHelperService staffHelperService;
    private final ApptConfigHelper apptConfigHelper;
    private final NotificationSender notificationSender;
    private final ApptNotificationDtoMapper notificationDtoMapper;

    @Qualifier(ApptThreadConfiguration.APPT_NOTIFICATION_EXECUTOR)
    private final ExecutorService notificationExecutor;

    //#region Main Entry Point

    /**
     * Expire a confirmed appointment.
     * Sets isExpired=true and expiredAt timestamp, and handles meeting cleanup for online consultations.
     * <p>
     * Code Review: COMPLETED
     *
     * @param apptId     The appointment ID to expire
     * @param errorTitle Error title for logging/error messages
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
    public void expire(@NotNull Long apptId, String errorTitle) {
        log.debug("Expiring appointment ID: {}", apptId);

        LocalDateTime now = LocalDateTime.now();

        // Lock appointment lifecycle for expiration
        apptHelper.lockApptLifecycle(apptId);

        // Fetch appointment entity
        ApptEntity appt = apptRepo.findById(apptId).orElseThrow();

        // Validate status is CONFIRMED and not already expired
        validateExpirationAllowed(appt);

        // Clone for audit
        ApptEntity oldAppt = appt.clone();

        // Update expiration fields
        appt.setIsExpired(true);
        appt.setExpiredAt(now);
        appt.setUpdatedAt(now);

        // Save
        apptRepo.save(appt);

        // Audit as system action
        auditHelperService.auditUpdatesAsSystem(appt, oldAppt);

        // If online consultation with meeting, clear participants and end meeting
        if (ConsultationMode.ONLINE.equals(appt.getConsultationMode()) && appt.getMeetingId() != null) {
            cleanupOnlineMeeting(appt.getMeetingId(), now);
        }

        // Post-commit: Send expiration notification to patient asynchronously
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // notificationExecutor.submit(() -> {
                //     try {
                //         PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(appt.getFacilityId(), appt.getPatientId());
                //         StaffEntity staff = staffHelperService.fetchAndAssertDoctor(appt.getFacilityId(), appt.getDoctorId(), "Failed to fetch doctor for notification after expiration");
                //         DoctorEntity doctorEntity = staffHelperService.requireDoctorEntityDoctor(staff);
                //         sendNotification(appt, patient, staff, doctorEntity);
                //     } catch (Exception e) {
                //         log.error("Failed to send expiration notification for apptId: {}", appt.getApptId(), e);
                //     }
                // });
            }
        });

        log.info("Successfully expired appointment ID: {}", apptId);
    }

    //#endregion

    //#region Validation Helpers

    /**
     * Validates that the appointment can be expired.
     * Checks that status is CONFIRMED and not already expired.
     * Code Review: COMPLETED
     */
    private void validateExpirationAllowed(ApptEntity appt) {
        ApptStatus status = appt.getStatus();
        if (!ApptStatus.CONFIRMED.equals(status)) {
            String message = String.format("Expiration not allowed for appointment status: %s. Only CONFIRMED appointments can be expired.", status);
            throw new IllegalStateException(message);
        }
        if (Boolean.TRUE.equals(appt.getIsExpired())) {
            String message = String.format("Appointment ID: %d is already expired.", appt.getApptId());
            throw new IllegalStateException(message);
        }
    }

    //#endregion

    //#region Meeting Cleanup

    /**
     * Cleanup online meeting - clear participants and end meeting if started.
     * Code Review: COMPLETED
     */
    private void cleanupOnlineMeeting(String meetingId, LocalDateTime now) {
        try {
            // Clear all participant sessions
            apptMeetingHelper.clearAllParticipantSessions(meetingId, now, null, null);

            // Only set meeting ended if it was actually started
            if (apptMeetingHelper.isMeetingStarted(meetingId)) {
                apptMeetingHelper.setMeetingEnded(meetingId, now, null, null);
            }
        } catch (Exception e) {
            log.error("Failed to cleanup meeting {} during expiration: {}", meetingId, e.getMessage(), e);
        }
    }

    //#endregion

    //#region Post-Commit Event Handling

    /**
     * Send appointment expired notifications to patient.
     * Handles Email notifications based on enabled channels.
     */
    private void sendNotification(
            ApptEntity appt,
            PatientEntity patient,
            StaffEntity staff,
            DoctorEntity doctor
    ) {
        sendEmailNotification(appt, patient, staff, doctor);
    }

    /**
     * Send email notification for appointment expiration (missed appointment).
     */
    private void sendEmailNotification(
            ApptEntity appt,
            PatientEntity patient,
            StaffEntity staff,
            DoctorEntity doctor
    ) {
        var expiredDto = notificationDtoMapper.buildExpiredPatientDto(appt, patient, staff, doctor);
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setEmail(patient.getEmail());
        notificationSender.sendNotification(MessageTemplateKeys.APPT_EXPIRED_PATIENT, recipient, expiredDto);
    }
    //#endregion
}
