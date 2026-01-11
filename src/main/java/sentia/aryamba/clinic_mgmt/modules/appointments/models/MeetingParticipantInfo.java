package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingParticipantInfo {
    private String meetingParticipantId;
    private Long staffId;
    private Long patientId;
    private String sessionToken;
}
