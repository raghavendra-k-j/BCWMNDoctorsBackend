package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingToken {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long meetingParticipantId;
    private String sessionId;
    private String sessionToken;
    private String videoProviderToken;
    private LocalDateTime sessionStartedAt;
}

