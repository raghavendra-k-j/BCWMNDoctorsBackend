package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingParticipantInfo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long meetingParticipantId;
    private String password;
    private UserType userType;
}
