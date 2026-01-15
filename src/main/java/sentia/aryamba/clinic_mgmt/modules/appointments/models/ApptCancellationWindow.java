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
public class ApptCancellationWindow {

    /**
     * Whether cancellation is allowed based on time constraints.
     */
    private boolean allowed;

    /**
     * The configured lead time (minutes) required before appointment start.
     */
    private Integer leadTimeMinutes;

    /**
     * The exact date/time after which cancellation is forbidden.
     */
    private LocalDateTime deadline;

    /**
     * If allowed = false, this contains the localized reason (e.g., "Too late").
     */
    private String notAllowedMessage;
}