package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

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

    private ApptDoctorInfo doctorInfo;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long doctorParticipantId;

    private ApptPatientInfo patientInfo;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long patientParticipantId;
    
    private List<MeetingParticipantInfo> guests;


    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private Integer durationInMinutes;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
}

