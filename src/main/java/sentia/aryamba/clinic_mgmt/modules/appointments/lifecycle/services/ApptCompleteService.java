package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptTemplateKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.config.ApptThreadConfiguration;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.services.ApptNotificationDtoMapper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptVisitRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptDetailsService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.notification.models.Channel;
import sentia.aryamba.clinic_mgmt.modules.notification.senders.EmailSender;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.time.LocalDateTime;
import java.util.concurrent.Executor;

/**
 * Marks an appointment as completed.
 * Code Review: COMPLETED
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptCompleteService {

    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    private final ApptRepo apptRepo;
    private final ApptVisitRepo apptVisitRepo;
    private final ApptHelper apptHelper;
    private final ApptDetailsService apptDetailsService;
    private final ApptMeetingHelper apptMeetingHelper;
    private final StaffAccessService staffAccessService;
    private final PatientHelperService patientHelperService;
    private final StaffHelperService staffHelperService;
    private final EmailSender emailSender;
    private final ApptNotificationDtoMapper notificationDtoMapper;
    private final ApptConfigHelper apptConfigHelper;

    @Qualifier(ApptThreadConfiguration.APPT_NOTIFICATION_EXECUTOR)
    private final Executor notificationExecutor;

    /**
     * Marks the appointment as completed.
     * Code Review: COMPLETED
     */
    @Transactional
    public ApptDetails completeAppt(@NotNull CurrentStaff actor, @NotNull Long apptId) {

        // Check Permission Before Locking
        boolean existsByDoctorIdAndApptId = apptRepo.existsByApptIdAndDoctorId(apptId, Long.parseLong(actor.getActorId()));
        if (!existsByDoctorIdAndApptId) {
            staffAccessService.checkPermission(actor, Permissions.ONLINE_APPOINTMENTS_COMPLETE);
        }

        LocalDateTime now = LocalDateTime.now();

        // Lock appointment lifecycle
        apptHelper.lockApptLifecycle(apptId);

        // Fetch appointment entity
        ApptEntity apptEntity = apptHelper.fetchAndAssertApptByFacilityIdAndApptId(
                actor.getFacilityId(), apptId, ms.get(MApptMgmt.complete_appt_failed_title));

        // Check if visit exists for this appointment
        if (!apptVisitRepo.findByApptId(apptId).isPresent()) {
            throw failComplete(HttpError.badRequest(ms.get(MApptMgmt.complete_appt_visit_not_found_detail)));
        }

        // If already completed, throw error
        if (ApptStatus.COMPLETED.equals(apptEntity.getStatus())) {
            throw failComplete(HttpError.badRequest(ms.get(MApptMgmt.complete_appt_status_already_completed_detail)));
        }

        // Only confirmed appointments can be completed
        if (!ApptStatus.CONFIRMED.equals(apptEntity.getStatus())) {
            throw failComplete(HttpError.badRequest(ms.get(MApptMgmt.complete_appt_status_not_confirmed_detail)));
        }

        // Clone appointment entity for audit
        ApptEntity oldApptEntity = apptEntity.clone();

        // Update appointment status to completed
        apptEntity.setStatus(ApptStatus.COMPLETED);
        apptEntity.setCompletedAt(now);
        apptEntity.setCompletedById(actor.getActorId());

        apptEntity.setUpdatedAt(now);
        apptEntity.setUpdatedByUserType(actor.getType());
        apptEntity.setUpdatedBy(actor.getActorId());

        // Save updated appointment entity
        apptRepo.save(apptEntity);

        // Audit
        auditHelperService.auditUpdates(apptEntity, oldApptEntity, actor.getType(), actor.getActorId());

        // Post-commit: Send completion notification to patient
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                notificationExecutor.execute(() -> {
                    try {
                        sendCompletionNotification(apptEntity);
                    } catch (Exception e) {
                        log.error("Failed to send completion notification for apptId: {}", apptEntity.getApptId(), e);
                    }
                });
            }
        });

        // If online consultation, handle meeting completion
        if (ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode()) && apptEntity.getMeetingId() != null) {
            boolean meetingStarted = apptMeetingHelper.isMeetingStarted(apptEntity.getMeetingId());

            // Always clear participant sessions
            apptMeetingHelper.clearAllParticipantSessions(apptEntity.getMeetingId(), now, actor.getType(), actor.getActorId());

            // Only set meeting ended if it was actually started
            if (meetingStarted) {
                apptMeetingHelper.setMeetingEnded(apptEntity.getMeetingId(), now, actor.getType(), actor.getActorId());
            }
        }

        return apptDetailsService.getApptDetailsById(actor, apptId);
    }

    /**
     * Sends appointment completion email notification to the patient.
     */
    private void sendCompletionNotification(ApptEntity appt) {
        var channels = apptConfigHelper.getCompletedNotificationChannels(appt.getFacilityId());

        PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(appt.getFacilityId(), appt.getPatientId());
        StaffEntity staff = staffHelperService.fetchAndAssertDoctor(appt.getFacilityId(), appt.getDoctorId(), "Failed to fetch doctor for notification after completion");
        DoctorEntity doctorEntity = staffHelperService.requireDoctorEntityDoctor(staff);

        // Build base notification DTO with common appointment details
        ApptBaseNotificationDto baseNotificationDto = notificationDtoMapper.buildBaseDto(appt, patient, staff, doctorEntity, null);

        // If enabled and patient has email, send completion email
        if (channels.contains(Channel.EMAIL) && StringUtils.isNotBlank(patient.getEmail())) {
            emailSender.sendEmailFromTemplate(patient.getEmail(), ApptTemplateKeys.EMAIL_APPT_COMPLETED_PATIENT, baseNotificationDto);
        }
    }


    /**
     * Code Review: COMPLETED
     */
    private HttpException failComplete(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.complete_appt_failed_title), error);
    }
}