package sentia.aryamba.clinic_mgmt.modules.appointments.models;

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
    private Long apptId;
    private ApptStatus apptStatus;

    private AttendeeRole attendeeRole;
    private String sessionId;

    private MeetingDoctorInfo doctorInfo;
    private MeetingPatientInfo patientInfo;

    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
    private Integer durationInMinutes;
}
