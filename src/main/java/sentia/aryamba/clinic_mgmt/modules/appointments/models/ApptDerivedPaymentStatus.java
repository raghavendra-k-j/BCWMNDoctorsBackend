package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Derived payment status computed from payment state, hold expiry, and refund details —
 * used for display and filtering purposes.
 */
public enum ApptDerivedPaymentStatus {

    /**
     * No payment is required — this is a free appointment.
     */
    NO_CHARGE,

    /**
     * Payment has not yet been made and the hold is still active.
     */
    PENDING,

    /**
     * Payment was not completed before the hold expired.
     */
    RESERVATION_EXPIRED,

    /**
     * Payment was successfully completed.
     */
    PAID,

    /**
     * Appointment was cancelled before any payment was made.
     */
    CANCELLED,

    /**
     * Payment was made but later partially or fully refunded.
     */
    REFUNDED,
}