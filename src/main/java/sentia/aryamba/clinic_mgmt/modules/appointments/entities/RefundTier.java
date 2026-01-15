package sentia.aryamba.clinic_mgmt.modules.appointments.entities;

/**
 * Refund tier based on cancellation timing relative to appointment start.
 */
public enum RefundTier {

    /**
     * Early cancellation - before the cutoff time.
     * Typically higher refund percentage.
     */
    EARLY,

    /**
     * Late cancellation - after the cutoff time.
     * Typically lower refund percentage.
     */
    LATE
}
