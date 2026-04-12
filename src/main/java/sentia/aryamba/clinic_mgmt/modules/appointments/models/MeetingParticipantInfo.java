package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MeetingParticipantInfo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long meetingParticipantId;
    private String name;
    private String password;
    private UserType userType;
    private LocalDateTime joinedAt;
    private PresenceLocation presenceLocation;

    /**
     * returns true if participant has joined the meeting.
     */
    public Boolean getIsJoined() {
        return joinedAt != null;
    }
}
