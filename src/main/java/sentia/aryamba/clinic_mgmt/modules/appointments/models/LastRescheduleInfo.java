package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Simplified reschedule info for ApptDetails.
 * Shows only the most recent reschedule with previous slot info.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class LastRescheduleInfo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long apptRescheduleId;

    private RescheduleSlotInfo previousSlot;

    private String rescheduleReason;
    private LocalDateTime rescheduledAt;

    private int totalRescheduleCount;
}
