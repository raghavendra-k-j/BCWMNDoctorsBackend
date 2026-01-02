package sentia.aryamba.clinic_mgmt.modules.verification.models;

/**
 * Status of an OTP record in the verification_otp table.
 */
public enum OtpStatus {

    /**
     * OTP has been sent to the user.
     */
    SENT,

    /**
     * OTP has been successfully verified.
     */
    VERIFIED,

    /**
     * OTP has expired (validity period passed).
     */
    EXPIRED,

    /**
     * OTP verification failed (max attempts exceeded or invalid).
     */
    FAILED
}
