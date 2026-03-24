package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.otpsession.models.OtpSessionData;

/**
 * Current verification-state payload for primary/secondary verification steps.
 * Carries mode, masked identifier, otp session metadata and must-verify flag.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VerificationStepState {

    /**
     * Verification channel selected for the current verification step.
     */
    private VerificationMode verificationMode;

    /**
     * Masked form of the verification identifier shown to the client.
     */
    private String maskedIdentifier;

    /**
     * Current OTP session metadata when an active session is available or null if not available.
     */
    private OtpSessionData otpSessionData;

    /**
     * Indicates whether this verification step is mandatory for progression.
     */
    private boolean mustVerify;
}
