package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class ApptCancellationInfo {
    private String reasonCode;
    private String reasonLabel;
    private String cancellationReason;
    private LocalDateTime canceledAt;
    private Boolean isSystemInitiated;
    private Actor cancelledBy;
}
