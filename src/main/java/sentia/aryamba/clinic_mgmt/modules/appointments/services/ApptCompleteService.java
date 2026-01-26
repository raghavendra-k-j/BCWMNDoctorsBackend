package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptCompleteReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Marks an appointment as completed.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptCompleteService {

    private final AppMessageSource ms;
    private final AuditHelperService auditHelperService;
    private final ApptRepo apptRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final ApptHelper apptHelper;
    private final ApptDetailsService apptDetailsService;
    private final ApptMeetingHelper apptMeetingHelper;
    private final StaffAccessService staffAccessService;

    /**
     * Marks the appointment as completed.
     * Code Review: COMPLETED
     */
    @Transactional
    public ApptDetails completeAppt(@NotNull CurrentStaff actor, @NotNull @Valid ApptCompleteReq req) {
        Long apptId = req.getApptId();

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

        // If online consultation, handle meeting completion
        if (ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode())) {
            closeMeeting(apptId, now, actor.getType(), actor.getActorId());
        }

        return apptDetailsService.getApptDetailsById(actor, apptId);
    }

    /**
     * Mark all participants of the given meeting as having left the meeting.
     * Sets their leftAt timestamp to the current time and clears their session tokens.
     * Code Review: COMPLETED
     */
    private void closeMeeting(
            @NotNull Long apptId,
            @NotNull LocalDateTime now,
            @NotNull UserType actorType,
            @NotNull String actorId
    ) {
        ApptMeetingEntity apptMeetingEntity = apptMeetingHelper.getApptMeetingByApptIdOrThrowDataIntegrityException(apptId);

        // Update meeting entity end time if not already set
        if (apptMeetingEntity.getEndedAt() == null) {
            // Clone for audit
            ApptMeetingEntity oldMeetingEntity = apptMeetingEntity.clone();

            // Update fields
            apptMeetingEntity.setEndedAt(now);
            apptMeetingEntity.setUpdatedAt(now);
            apptMeetingEntity.setUpdatedByUserType(actorType);
            apptMeetingEntity.setUpdatedBy(actorId);

            // Save
            apptMeetingRepo.save(apptMeetingEntity);

            // Audit
            auditHelperService.auditUpdates(apptMeetingEntity, oldMeetingEntity, actorType, actorId);
        }

        // Fetch all participants of the meeting
        List<MeetingParticipantEntity> participants = meetingParticipantRepo.findAllByApptMeetingId(apptMeetingEntity.getApptMeetingId());

        // Prepare Batch Audit
        List<AuditReq> auditBatch = new ArrayList<>();

        for (MeetingParticipantEntity participant : participants) {
            // Clone for Audit
            MeetingParticipantEntity oldParticipant = participant.clone();

            // Update leftAt if not already set
            if (participant.getLeftAt() == null) {
                participant.setLeftAt(now);
            }
            participant.setSessionToken(null);
            participant.setIsLive(false);

            // Prepare audit request
            AuditReq req = auditHelperService.prepareAuditUpdates(participant, oldParticipant, actorType, actorId);
            if (req != null) {
                auditBatch.add(req);
            }
        }

        // Batch Save & Audit
        meetingParticipantRepo.saveAll(participants);
        auditHelperService.doAuditBatch(auditBatch);
    }

    /**
     * Code Review: COMPLETED
     */
    private HttpException failComplete(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.complete_appt_failed_title), error);
    }
}