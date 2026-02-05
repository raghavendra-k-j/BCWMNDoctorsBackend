package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Enum representing Appointment Filter Status
 * Code Review: COMPLETED
 */
public enum ApptFilterStatus {
    /**
     * All Appointments
     */
    ALL,

    /**
     * Any Action Required
     */
    ACTION_REQUIRED,

    /**
     *
     * */
    PAYMENT_PENDING,
    REPORTS_UPLOAD_PENDING,
    UPCOMING,
    COMPLETED,
    CANCELLED,
}