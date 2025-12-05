package sentia.aryamba.clinic_mgmt.modules.appointments.models;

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
public class ApptMeetingDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptMeetingId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;

    private String doctorLink;
    private String coHostLink;
    private String patientLink;
    private String coParticipantLink;
}
