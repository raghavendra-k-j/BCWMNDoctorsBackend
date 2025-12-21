package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response after initiating a password reset flow.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InitiateResetRes {

    /**
     * The verification ID to use for OTP verification and password reset.
     */
    private Long verificationId;

    /**
     * The masked identifier (e.g., "j***@e***le.com" or "****1234").
     * Used to display to the user without revealing the full identifier.
     */
    private String maskedIdentifier;

    /**
     * The channel through which the OTP was sent.
     */
    private String channel;
}
