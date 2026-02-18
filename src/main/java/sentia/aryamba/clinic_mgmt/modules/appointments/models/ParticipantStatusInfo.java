package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Lightweight participant status info for meeting status polling.
 * Contains only core info needed to display who is in the lobby or call.
 * Code Review: COMPLETED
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
     * Role of the participant in the meeting.
     */
    private AttendeeRole role;

    /**
     * Current presence location of the participant.
     * Computed based on presenceLocation, lastActive and threshold
     */
    private PresenceLocation effectivePresenceLocation;

    /**
     * Last time the participant's session was active.
     */
    private LocalDateTime lastActiveAt;
}
