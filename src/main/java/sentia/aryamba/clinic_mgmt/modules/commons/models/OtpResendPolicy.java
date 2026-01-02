package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Defines exponential backoff rules for OTP resend throttling.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OtpResendPolicy {

    /**
     * Base wait time in seconds for the first resend.
     */
    private int initialDelaySeconds;

    /**
     * Number of attempts allowed at initialDelay before backoff begins.
     */
    private int backoffThreshold;

    /**
     * Growth factor for the delay after exceeding the threshold.
     */
    private double multiplier;

    /**
     * The maximum allowed delay (cap) in seconds.
     */
    private int maxDelaySeconds;
}