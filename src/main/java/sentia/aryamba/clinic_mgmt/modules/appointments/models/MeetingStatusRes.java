package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import java.time.LocalDateTime;
import java.util.List;

import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Lightweight response for meeting status polling.
 * Used by pre-call page to check if meeting has started and who is live.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingStatusRes {

    /**
     * Whether the meeting has been started by the doctor.
     */
    private Boolean isStarted;

    /**
     * When the meeting was started (null if not started).
     */
    private LocalDateTime startedAt;

    /**
     * List of participants with their live status.
     */
    private List<ParticipantStatusInfo> participants;

    /**
     * Whether the doctor/host is currently in the call room (IN_CALL presence location).
     */
    private Boolean isLiveNow;

    /**
     * Current status of the appointment linked to this meeting.
     * Clients can use this to detect appointment completion and show appropriate messages.
     */
    private ApptStatus apptStatus;
}
