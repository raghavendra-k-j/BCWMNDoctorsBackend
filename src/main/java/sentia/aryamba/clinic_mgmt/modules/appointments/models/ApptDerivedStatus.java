package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Enum representing Appointment Derived Status
 * Code Review: COMPLETED
 */
public enum ApptDerivedStatus {

    /**
     * Appointment Status is pending and slotExpiresAt is in the future
     */
    PAYMENT_PENDING,

    /**
     * Appointment Status is pending and slotExpiresAt is in the past
     */
    RESERVATION_EXPIRED,

    /**
     * Appointment Status is confirmed
     */
    CONFIRMED,

    /**
     * Appointment is completed
     */
    COMPLETED,

    /**
     * Appointment is cancelled
     */
    CANCELLED,

    /**
     * Appointment was confirmed but expired
     */
    EXPIRED,
}
