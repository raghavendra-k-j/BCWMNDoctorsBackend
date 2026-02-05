package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Enum representing Appointment Payment Filter Status
 * Code Review: COMPLETED
 */
public enum ApptPaymentFilterStatus {
    NO_CHARGE,
    PENDING,
    SUCCESS,
    CANCELLED,
    PARTIALLY_REFUNDED,
    FULLY_REFUNDED,
    NON_REFUNDABLE
}