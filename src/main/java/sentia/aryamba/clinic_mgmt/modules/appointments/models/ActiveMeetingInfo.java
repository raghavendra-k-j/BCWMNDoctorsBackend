package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Response DTO for active meeting information.
 * Used when querying for the currently active meeting of a user.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ActiveMeetingInfo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptId;
    
    @JsonSerialize(using = ToStringSerializer.class)
    private Long meetingId;
    
    private LocalDateTime lastActiveAt;
}
