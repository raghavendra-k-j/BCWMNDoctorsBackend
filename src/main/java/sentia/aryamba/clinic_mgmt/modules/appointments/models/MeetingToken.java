package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingToken {
    private String sessionId;
    private String token;           // Zoom JWT
    private String sessionToken;    // Our session token
    private String meetingParticipantId;
}

