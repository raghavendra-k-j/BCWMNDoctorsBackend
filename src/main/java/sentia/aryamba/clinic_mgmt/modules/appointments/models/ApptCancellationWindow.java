package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Result of cancellation window computation.
 * Contains both pure computational results and optional presentation data.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApptCancellationWindow {

    /** Whether cancellation is allowed based on time constraints. */
    private boolean allowed;

    /** The configured lead time (minutes) before appointment start. */
    private Integer leadTimeMinutes;

    /** Cutoff time after which cancellation is forbidden. Null if leadTimeMinutes is 0. */
    private LocalDateTime deadline;

    /** The reference "now" time used for comparison. */
    private LocalDateTime wrtDateTime;

    /**
     * Optional user-friendly message explaining why cancellation is not allowed.
     * Null when allowed=true or when message generation is not requested.
     * This is a presentation concern, not part of the core computation.
     */
    private String notAllowedMessage;
}