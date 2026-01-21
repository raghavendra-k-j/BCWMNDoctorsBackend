package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompleteApptService {

    private final ApptRepo apptRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final ApptHelper apptHelper;
    private final ApptDetailsService apptDetailsService;

    /**
     * Marks the appointment as completed.
     * - Updates appointment status to COMPLETED
     * - Records the meeting end time
     * - Marks all participants as left
     */
    @Transactional
    public ApptDetails completeAppt(CurrentStaff actor, Long apptId) {
        ApptEntity apptEntity = apptHelper.getApptByFacilityIdAndApptIdOrThrow(actor.getFacilityId(), apptId);

        // Update appointment status to COMPLETED
        apptEntity.setStatus(ApptStatus.COMPLETED);
        apptEntity.setUpdatedBy(actor.getId());;
        apptRepo.save(apptEntity);

        // Update meeting entity with end time
        var meetingOpt = apptMeetingRepo.findFirstByApptId(apptId);
        if (meetingOpt.isPresent()) {
            ApptMeetingEntity meeting = meetingOpt.get();
            meeting.setEndedAt(LocalDateTime.now());
            apptMeetingRepo.save(meeting);

            // Mark all participants as left
            markAllParticipantsAsLeft(meeting.getApptMeetingId());
        }

        return apptDetailsService.getApptDetailsById(actor, apptId);
    }

    private void markAllParticipantsAsLeft(Long meetingId) {
        List<MeetingParticipantEntity> participants = meetingParticipantRepo.findAllByApptMeetingId(meetingId);
        LocalDateTime now = LocalDateTime.now();

        for (MeetingParticipantEntity participant : participants) {
            if (participant.getLeftAt() == null) {
                participant.setLeftAt(now);
                participant.setSessionToken(null);
            }
        }
        meetingParticipantRepo.saveAll(participants);
    }
}
