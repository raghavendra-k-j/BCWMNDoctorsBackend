package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services;

import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptVisitRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptDetailsService;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.BranchRepo;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.repos.FacilityRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.LocalDateTime;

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
    private final FacilityRepo facilityRepo;
    private final BranchRepo branchRepo;
    private final PatientRepo patientRepo;
    private final StaffRepo staffRepo;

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

        // Register post-commit callback for sending notifications
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {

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
     * Code Review: COMPLETED
     */
    private HttpException failComplete(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.complete_appt_failed_title), error);
    }
}