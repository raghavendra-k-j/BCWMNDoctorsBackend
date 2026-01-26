package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptCancellationWindowDto {
    private LocalDateTime apptStartsAt;
    private int leadTimeMinutes;
    private LocalDateTime deadline;
    private LocalDateTime wrtDateTime;
    private boolean allowed;
}
