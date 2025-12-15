package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@Setter
@Getter
@NoArgsConstructor
public class ApptConfigurations {
    private LocalDate bookingDateLimit;
    private Integer staffRescheduleMinLeadTimeMinutes;
    private Integer patientCancellationMinLeadTimeMinutes;
    private Integer staffCancellationMinLeadTimeMinutes;
}