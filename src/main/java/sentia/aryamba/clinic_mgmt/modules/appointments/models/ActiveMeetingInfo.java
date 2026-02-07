package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO representing active meeting for an appointment.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ActiveMeetingInfo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;
    private String apptMeetingId;
    private String patientId;
}