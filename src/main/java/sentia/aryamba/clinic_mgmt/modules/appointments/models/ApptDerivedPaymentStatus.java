package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Derived Payment Status for Appointment
 * Code Review: COMPLETED
 */
public enum ApptDerivedPaymentStatus {

    /**
     * No Payment Required(Free Appointment)
     */
    NO_CHARGE,

    /**
     * Payment Pending(Payment Yet to be made)
     */
    PENDING,

    /**
     * Reservation Expired(Payment was not made before slot expiry)
     */
    RESERVATION_EXPIRED,

    /**
     * Paid(Payment Completed)
     */
    PAID,

    /**
     * Cancelled(Appointment Cancelled Before Payment)
     */
    CANCELLED,

    /**
     * Refunded(Payment was Made, But Later either partially or fully refunded)
     */
    REFUNDED,
}
