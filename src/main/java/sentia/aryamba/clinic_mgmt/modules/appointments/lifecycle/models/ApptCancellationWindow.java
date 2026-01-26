package sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * DTO representing the appointment cancellation window.
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@Getter
public class ApptCancellationWindow {

    /**
     * Indicates whether cancellation is allowed within this window
     */
    private boolean allowed;

    /**
     * Lead time in minutes required before the appointment start time.
     * Example: If lead time is 60 minutes and the appointment starts at 10:00 AM,
     * the deadline to cancel would be 9:00 AM.
     */
    private int leadTimeMinutes;

    /**
     * Calculated deadline for cancellation.
     * If leadTimeMinutes is zero, the deadline will be null.
     */
    private LocalDateTime deadline;

    /**
     * Timestamp indicating when this window was calculated
     */
    private LocalDateTime wrtDateTime;
}