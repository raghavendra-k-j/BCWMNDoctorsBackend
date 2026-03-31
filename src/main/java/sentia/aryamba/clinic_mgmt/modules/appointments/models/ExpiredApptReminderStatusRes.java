package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ExpiredApptReminderStatusRes {
    private Long count;
    private Integer reminderIntervalMinutes;
    private LocalDateTime evaluatedAt;
}
