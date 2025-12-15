package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

/**
 * Configuration keys for appointment business rules.
 */
public class ApptCommonConst {

    // Booking window constraints
    public static final String KEY_BOOKING_MIN_ADVANCE_MINUTES = "appointments.booking-min-advance-minutes";
    public static final String KEY_RESCHEDULE_MIN_ADVANCE_MINUTES = "appointments.reschedule-min-advance-minutes";
    public static final String KEY_MAX_FUTURE_BOOKING_DAYS = "appointments.max-future-booking-days";

    // Action lead times
    public static final String KEY_STAFF_RESCHEDULE_MIN_LEAD_TIME_MINUTES = "appointments.staff-reschedule-min-lead-time-minutes";
    public static final String KEY_STAFF_CANCEL_MIN_LEAD_TIME_MINUTES = "appointments.staff-cancel-min-lead-time-minutes";
    public static final String KEY_PATIENT_CANCEL_MIN_LEAD_TIME_MINUTES = "appointments.patient-cancel-min-lead-time-minutes";

    // Slot management
    public static final String KEY_SLOT_HOLD_DURATION_MINUTES = "appointments.slot-hold-duration-minutes";

    // Refund configuration
    public static final String KEY_FULL_REFUND_WINDOW_MINUTES = "appointments.full-refund-window-minutes";
    public static final String KEY_REFUND_PROCESSING_FEE = "appointments.refund-processing-fee";
    public static final String KEY_PARTIAL_REFUND_PERCENTAGE = "appointments.partial-refund-percentage";
    public static final String KEY_STAFF_CAN_EDIT_REFUND = "appointments.staff-can-edit-refund";

    // Email notification configuration
    public static final String KEY_EMAIL_NOTIFY_ON_CREATE = "appointments.email-notify-on-create";
    public static final String KEY_EMAIL_NOTIFY_ON_CONFIRM = "appointments.email-notify-on-confirm";
    public static final String KEY_EMAIL_NOTIFY_ON_RESCHEDULE = "appointments.email-notify-on-reschedule";
    public static final String KEY_EMAIL_NOTIFY_ON_CANCEL = "appointments.email-notify-on-cancel";

    // Email template configuration (DB-configurable, falls back to default file if not set)
    public static final String KEY_EMAIL_TEMPLATE_CREATED_PATIENT = "appointments.email-template.created-patient";
    public static final String KEY_EMAIL_TEMPLATE_CREATED_DOCTOR = "appointments.email-template.created-doctor";
    public static final String KEY_EMAIL_TEMPLATE_CONFIRMED_PATIENT = "appointments.email-template.confirmed-patient";
    public static final String KEY_EMAIL_TEMPLATE_CONFIRMED_DOCTOR = "appointments.email-template.confirmed-doctor";
    public static final String KEY_EMAIL_TEMPLATE_RESCHEDULED_PATIENT = "appointments.email-template.rescheduled-patient";
    public static final String KEY_EMAIL_TEMPLATE_RESCHEDULED_DOCTOR = "appointments.email-template.rescheduled-doctor";
    public static final String KEY_EMAIL_TEMPLATE_CANCELLED_PATIENT = "appointments.email-template.cancelled-patient";
    public static final String KEY_EMAIL_TEMPLATE_CANCELLED_DOCTOR = "appointments.email-template.cancelled-doctor";
}