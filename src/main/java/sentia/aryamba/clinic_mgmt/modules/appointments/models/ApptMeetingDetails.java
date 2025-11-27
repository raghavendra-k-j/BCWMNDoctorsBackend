package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptMeetingDetails {
    private Long apptMeetingId;
    private Long apptId;
    private String hostLink;
    private String participantLink;
}
