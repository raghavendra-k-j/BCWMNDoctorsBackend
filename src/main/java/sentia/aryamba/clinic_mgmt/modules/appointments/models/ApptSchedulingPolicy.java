package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Appointment configuration settings for a facility.
 * Used for API responses and validation logic.
 * <p>
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApptSchedulingPolicy {
    private LocalDate bookingDateLimit;
    private Integer bookingMinAdvanceMinutes;
    private Integer rescheduleMinAdvanceMinutes;
    private Integer rescheduleMinLeadTimeMinutes;
    private Integer cancellationMinLeadTimeMinutes;
}