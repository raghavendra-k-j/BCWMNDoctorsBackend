package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Derived appointment status computed from the base status, hold expiry,
 * and expiration state — used for display and filtering purposes.
 */
public enum ApptDerivedStatus {

    /**
     * Appointment is awaiting payment — base status is PENDING
     * and the hold has not yet expired.
     */
    PAYMENT_PENDING,

    /**
     * Appointment hold expired before payment was completed —
     * base status is PENDING and the hold expiry is in the past.
     */
    RESERVATION_EXPIRED,

    /**
     * The appointment is confirmed — either payment was received,
     * or no payment was required (free appointment).
     */
    CONFIRMED,

    /**
     * The appointment has been completed.
     */
    COMPLETED,

    /**
     * The appointment was cancelled.
     */
    CANCELLED,

    /**
     * The appointment was confirmed but the status was not updated
     * after the appointment end time passed, including the buffer period.
     */
    EXPIRED,
}