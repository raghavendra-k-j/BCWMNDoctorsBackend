package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

/**
 * Configuration keys for appointment business rules.
 */
public class ApptKeys {

    //#region Booking Limits

    /**
     * Minimum buffer time required before booking a new slot.
     * Purpose: Prevents "surprise" bookings by ensuring doctors have enough notice before a patient arrives.
     * Example: 30 mins -> At 10:00 AM, the earliest bookable slot is 10:30 AM.
     */
    public static final String BOOKING_MIN_ADVANCE_MINUTES = "appointments.booking-min-advance-minutes";

    /**
     * Minimum buffer time required when choosing a new slot during rescheduling.
     * Purpose: Prevents users from bypassing booking limits by rescheduling into an immediate slot.
     * Example: 60 mins -> At 2:00 PM, a user can only reschedule their appointment to a slot after 3:00 PM.
     */
    public static final String RESCHEDULE_MIN_ADVANCE_MINUTES = "appointments.reschedule-min-advance-minutes";

    /**
     * The maximum booking horizon in days.
     * Purpose: Controls how far into the future the calendar is open to prevent scheduling too far out.
     * Example: 7 days -> On Jan 1st, patients can only book dates up to Jan 8th.
     */
    public static final String MAX_FUTURE_BOOKING_DAYS = "appointments.max-future-booking-days";
    //#endregion

    //#region Action Cut-off Times

    /**
     * How close to the appointment time staff can reschedule.
     * Purpose: Enforces a lock-in period for administrative stability just before the appointment.
     * Example: 15 mins -> A 4:00 PM appointment is locked for rescheduling after 3:45 PM. Set to 0 to allow rescheduling at any time.
     */
    public static final String STAFF_RESCHEDULE_MIN_LEAD_TIME_MINUTES = "appointments.staff-reschedule-min-lead-time-minutes";

    /**
     * How close to the appointment time patients can reschedule.
     * Purpose: Usually stricter than staff limits to prevent last-minute schedule disruption.
     * Example: 60 mins -> A 4:00 PM appointment is locked for rescheduling after 3:00 PM. Set to 0 to allow rescheduling at any time.
     */
    public static final String PATIENT_RESCHEDULE_MIN_LEAD_TIME_MINUTES = "appointments.patient-reschedule-min-lead-time-minutes";

    /**
     * How close to the appointment time staff can cancel.
     * Purpose: Prevents accidental cancellations when the patient is likely already at the clinic.
     * Example: 15 mins -> A 5:00 PM appointment cannot be cancelled after 4:45 PM. Set to 0 to allow cancelling at any time.
     */
    public static final String STAFF_CANCEL_MIN_LEAD_TIME_MINUTES = "appointments.staff-cancel-min-lead-time-minutes";

    /**
     * How close to the appointment time patients can cancel.
     * Purpose: Discourages last-minute dropouts and ensures the doctor's time is respected.
     * Example: 120 mins -> A 5:00 PM appointment cannot be cancelled after 3:00 PM. Set to 0 to allow cancelling at any time.
     */
    public static final String PATIENT_CANCEL_MIN_LEAD_TIME_MINUTES = "appointments.patient-cancel-min-lead-time-minutes";

    //#endregion

    //#region Slot Management

    /**
     * Temporary reservation duration while the user is paying.
     * Purpose: Locks the slot to prevent double-booking while the user completes the payment gateway process.
     * Example: 10 mins -> A slot selected at 9:00 AM is released at 9:10 AM if unpaid.
     */
    public static final String SLOT_HOLD_DURATION_MINUTES = "appointments.slot-hold-duration-minutes";


    /**
     * Buffer time in minutes for confirmed appointments before they are auto-expired.
     * Example: 180 mins(3 hours) -> If an appointment is confirmed but not completed within 3 hours wrt end time, it
     * will be auto-expired. Set to -1 to disable auto-expiry.
     * */
    public static final String APPT_AUTO_EXPIRY_BUFFER_MINUTES = "appointments.auto-expiry-buffer-minutes";

    /**
     * Reminder interval in minutes for staff/doctor expired appointment nudges.
     * Example: 60 -> Show reminder again 60 minutes after the user last dismissed it,
     * if expired appointments still exist. Set to 0 or less to disable reminders.
     */
    public static final String APPT_EXPIRED_REMINDER_INTERVAL_MINUTES = "appointments.expired-reminder-interval-minutes";

    //#endregion

    //#region Refunds

    /**
     * Refund percentage for early cancellation (before cutoff).
     * Purpose: Determines the refund amount when the user cancels well in advance.
     * Example: 100 -> Full refund; 80 -> 80% refund.
     */
    public static final String EARLY_REFUND_PERCENTAGE = "appointments.early-refund-percentage";

    /**
     * Refund percentage for late cancellation (after cutoff).
     * Purpose: Determines the refund amount when the user cancels close to the appointment time.
     * Example: 50 -> 50% refund; 0 -> No refund.
     */
    public static final String LATE_REFUND_PERCENTAGE = "appointments.late-refund-percentage";

    /**
     * Time before appointment (in minutes) that separates early from late cancellation.
     * Purpose: Defines the threshold between the "Early" and "Late" refund policies.
     * Example: 1440 (24h) -> Cancelling 25 hours prior is "Early"; cancelling 23 hours prior is "Late".
     */
    public static final String EARLY_REFUND_CUTOFF_MINUTES = "appointments.early-refund-cutoff-minutes";

    /**
     * Whether staff can manually edit the calculated refund amount.
     * Purpose: Allows administrative override of the automated refund policy for special cases.
     * Example: true -> Staff can change a 50% refund to 100% manually.
     */
    public static final String STAFF_CAN_EDIT_REFUND = "appointments.staff-can-edit-refund";

    //#endregion

    //#region Notification Configuration

    /**
     * Active channels for appointment creation events.
     * Purpose: Configures which adapters are triggered when an appointment is created.
     * Example: "EMAIL,SMS,WHATSAPP"
     */
    public static final String APPOINTMENT_CREATE_CHANNELS = "appointments.notifications.create.channels";

    /**
     * Active channels for appointment confirmation events.
     * Purpose: Configures which adapters are triggered when an appointment is confirmed by the system or staff.
     * Example: "EMAIL,SMS"
     */
    public static final String APPOINTMENT_CONFIRM_CHANNELS = "appointments.notifications.confirm.channels";

    /**
     * Active channels for appointment reschedule events.
     * Purpose: Configures which adapters are triggered when an appointment time is changed.
     * Example: "SMS,WHATSAPP"
     */
    public static final String APPOINTMENT_RESCHEDULE_CHANNELS = "appointments.notifications.reschedule.channels";

    /**
     * Active channels for appointment cancellation events.
     * Purpose: Configures which adapters are triggered when an appointment is cancelled.
     * Example: "EMAIL,SMS"
     */
    public static final String APPOINTMENT_CANCEL_CHANNELS = "appointments.notifications.cancel.channels";

    /**
     * Active channels for appointment completion events.
     * Purpose: Configures which adapters are triggered when an appointment is marked as completed (e.g., for feedback requests).
     * Example: "EMAIL,WHATSAPP"
     */
    public static final String APPOINTMENT_COMPLETED_CHANNELS = "appointments.notifications.completed.channels";

    /**
     * Active channels for appointment expiration events.
     * Purpose: Configures which adapters are triggered when an appointment is expired.
     * Example: "EMAIL,WHATSAPP"
     */
    public static final String APPOINTMENT_EXPIRED_CHANNELS = "appointments.notifications.expired.channels";

    //#endregion

    //#region System Messages

    /**
     * System-generated cancellation reason for payment timeout auto-cancellations.
     * Purpose: Configurable message shown when appointments are auto-cancelled due to payment timeout.
     */
    public static final String SYSTEM_CANCELLATION_REASON_PAYMENT_TIMEOUT = "appointments.system-cancellation-reason-payment-timeout";

    //#endregion

    //#region Payment Gateway
    
    /**
     * Minimum interval in seconds between payment gateway sync requests.
     * Purpose: Rate limits PG status checks to avoid API throttling.
     * Example: 30 -> Sync at most once every 30 seconds.
     */
    public static final String PG_SYNC_MIN_INTERVAL_SECONDS = "appointments.pg-sync-min-interval-seconds";

    //#endregion

    //#region Lock Keys
    /**
     * Lock key pattern for appointment booking to prevent double booking.
     * Format: appt_booking_patient:%s
     */
    public static final String LOCK_APPT_BOOKING_PATIENT_KEY_PATTERN = "appt_booking_patient:%s";

    /**
     * Lock key pattern for appointment lifecycle actions (Reschedule, Cancel, Confirm).
     * Format: appt_lifecycle:%s
     */
    public static final String LOCK_APPT_LIFECYCLE_KEY_PATTERN = "appt_lifecycle:%s";
    //#endregion
}
