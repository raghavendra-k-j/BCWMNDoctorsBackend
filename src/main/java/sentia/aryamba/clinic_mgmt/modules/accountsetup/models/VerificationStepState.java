package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.models.OtpSessionData;

/**
 * Current verification-state payload for primary/secondary verification steps.
 * Carries mode, masked identifier, otp session metadata, must-verify flag,
 * and whether the identifier can be edited before OTP initiation.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerificationStepState {

    /**
     * Verification mode for the current verification step.
     */
    private VerificationMode verificationMode;

    /**
     * Masked form of the verification identifier shown to the client.
     * Not null for primary verification step; may be null for secondary verification step.
     * If null client can send the identifier again for secondary verification step.
     */
    private String maskedIdentifier;

    /**
     * Current OTP session metadata when an active session is available or null if not available.
     */
    private OtpSessionData otpSessionData;

    /**
     * Indicates whether this verification step is mandatory for progression or can be skipped.
     * For primary verification step, this is always true.
     * For secondary verification step, this can be true or false based on the account setup configuration and user type.
     */
    private boolean mustVerify;

    /**
     * Indicates whether the client may edit the identifier used for this verification step.
     */
    private boolean canEditIdentifier;

}
