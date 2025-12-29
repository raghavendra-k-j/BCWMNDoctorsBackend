package sentia.aryamba.clinic_mgmt.modules.verification.models;

/**
 * Status of a verification request.
 */
public enum VerificationStatus {

    /**
     * OTP has been sent and awaiting verification.
     */
    PENDING,

    /**
     * OTP verified successfully.
     */
    VERIFIED,

    /**
     * Request expired (OTP validity period passed or superseded by new request).
     */
    EXPIRED,

    /**
     * Request failed (max attempts exceeded).
     */
    FAILED
}
