package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Enum representing Appointment Payment Filter Status
 * Code Review: COMPLETED
 */
public enum ApptPaymentFilterStatus {
    ALL,
    NO_CHARGE,
    PENDING_PAYMENT,
    PAID,
    CANCELLED,
    PARTIALLY_REFUNDED,
    FULLY_REFUNDED,
    NON_REFUNDABLE
}