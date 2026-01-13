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

    /**
     * Whether patients can create their own appointments.
     */
    public static final String PATIENT_SELF_BOOKING_ENABLED = "appointments.patient-self-booking-enabled";

    /**
     * Whether patients can reschedule their own appointments.
     */
    public static final String PATIENT_SELF_RESCHEDULE_ENABLED = "appointments.patient-self-reschedule-enabled";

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

    //#endregion

    //#region Refunds

    /**
     * Notice period required to get a 100% refund.
     * Purpose: Defines the "penalty-free" cancellation window.
     * Example: 1440 mins (24h) -> To get a full refund for tomorrow 10 AM, cancel by today 10 AM.
     */
    public static final String FULL_REFUND_WINDOW_MINUTES = "appointments.full-refund-window-minutes";

    /**
     * Refund percentage if cancelled late (after the full refund window).
     * Purpose: Determines the penalty fee retained by the clinic for late cancellations.
     * Example: 50 -> A ₹100 appointment refunds ₹50 if cancelled late.
     */
    public static final String PARTIAL_REFUND_PERCENTAGE = "appointments.partial-refund-percentage";

    /**
     * Whether staff can manually override the calculated refund amount.
     * Purpose: Grants frontend permission to show an editable refund input field for exceptions.
     * Example: true -> Staff sees an input field to change a ₹50 refund to ₹80.
     */
    public static final String STAFF_CAN_EDIT_REFUND = "appointments.staff-can-edit-refund";

    //#endregion

    //#region Notification Configuration

    /**
     * Comma-separated list of active channels (e.g., "EMAIL,SMS,WHATSAPP") for specific events.
     * Used by the notification service to determine which adapters to trigger.
     */
    public static final String APPOINTMENT_CREATE_CHANNELS = "appointments.notifications.create.channels";
    public static final String APPOINTMENT_CONFIRM_CHANNELS = "appointments.notifications.confirm.channels";
    public static final String APPOINTMENT_RESCHEDULE_CHANNELS = "appointments.notifications.reschedule.channels";
    public static final String APPOINTMENT_CANCEL_CHANNELS = "appointments.notifications.cancel.channels";
    public static final String APPOINTMENT_COMPLETED_CHANNELS = "appointments.notifications.completed.channels";

    //#endregion
}