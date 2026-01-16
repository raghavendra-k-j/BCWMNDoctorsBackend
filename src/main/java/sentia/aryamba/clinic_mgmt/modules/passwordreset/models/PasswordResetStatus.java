package sentia.aryamba.clinic_mgmt.modules.passwordreset.models;

/**
 * Status of a password reset request.
 */
public enum PasswordResetStatus {

    /**
     * OTP has been sent and awaiting verification.
     */
    PENDING,

    /**
     * OTP verified, awaiting password change.
     */
    VERIFIED,

    /**
     * Password has been successfully changed.
     */
    COMPLETED,

    /**
     * Request expired (OTP validity period passed or superseded by new request).
     */
    EXPIRED,

    /**
     * Request failed (max attempts exceeded).
     */
    FAILED
}
