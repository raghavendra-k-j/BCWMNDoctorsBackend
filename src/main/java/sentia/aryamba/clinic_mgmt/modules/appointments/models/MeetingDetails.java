package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MeetingDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;
    private ApptStatus apptStatus;

    private AttendeeRole attendeeRole;
    private String sessionId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long meetingParticipantId;

    private MeetingDoctorInfo doctorInfo;
    private MeetingPatientInfo patientInfo;

    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private Integer durationInMinutes;
}

