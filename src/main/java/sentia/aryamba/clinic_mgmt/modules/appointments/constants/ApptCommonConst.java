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
}