package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Lightweight participant status info for meeting status polling.
 * Contains only core info needed to display who is in the lobby or call.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ParticipantStatusInfo {

    /**
     * Unique identifier for the participant.
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long participantId;

    /**
     * Role of the participant in the meeting (DOCTOR, PATIENT, or null for guest).
     */
    private AttendeeRole role;

    /**
     * Current presence location of the participant.
     * OFFLINE: Not connected, IN_LOBBY: On pre-call page, IN_CALL: In the actual call.
     * Computed based on stored presenceLocation AND lastActiveAt within threshold (30 seconds).
     */
    private PresenceLocation presenceLocation;

    /**
     * Last time the participant's session was active.
     */
    private LocalDateTime lastActiveAt;
}
