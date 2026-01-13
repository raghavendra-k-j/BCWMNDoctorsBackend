package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Appointment configuration settings for a facility.
 * Used for API responses and validation logic.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptConfigurations {

    // Booking window constraints
    private LocalDate bookingDateLimit;
    private Integer bookingMinAdvanceMinutes;
    private Integer rescheduleMinAdvanceMinutes;

    // Action lead times
    private Integer staffRescheduleMinLeadTimeMinutes;
    private Integer patientRescheduleMinLeadTimeMinutes;
    private Integer staffCancellationMinLeadTimeMinutes;
    private Integer patientCancellationMinLeadTimeMinutes;
}