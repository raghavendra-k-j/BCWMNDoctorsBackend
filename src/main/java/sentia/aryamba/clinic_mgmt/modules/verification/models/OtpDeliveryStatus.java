package sentia.aryamba.clinic_mgmt.modules.verification.models;

public enum OtpDeliveryStatus {

    /**
     * Initial state: Record created in database, delivery logic not yet executed.
     */
    PENDING,

    /**
     * Successfully handed over to the SMS/Email provider gateway.
     */
    SUBMITTED,

    /**
     * Failed to reach the provider gateway (e.g., Network error, Invalid API Key).
     */
    SUBMISSION_FAILED,

    /**
     * Gateway confirmed the message reached the user's device.
     */
    DELIVERED,

    /**
     * Gateway accepted the request but failed to deliver it to the user
     * (e.g., Invalid number, Carrier block).
     */
    DELIVERY_FAILED
}