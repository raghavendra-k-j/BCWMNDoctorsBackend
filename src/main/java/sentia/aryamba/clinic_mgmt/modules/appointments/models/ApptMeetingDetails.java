package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptMeetingDetails {

    private String apptMeetingId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;

    private List<MeetingParticipantInfo> participants;

    private Boolean isStarted;

    private LocalDateTime startedAt;

    private Boolean isLiveNow;
}

