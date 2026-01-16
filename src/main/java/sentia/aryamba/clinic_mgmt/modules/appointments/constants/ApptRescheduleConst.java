package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

/**
 * Constants for the Appointment Reschedule table.
 */
public class ApptRescheduleConst {

    // Table Name
    public static final String TBL_APPT_RESCHEDULE = "appointment_reschedule";

    // Column Names
    public static final String COL_APPT_RESCHEDULE_ID = "appointment_reschedule_id";
    public static final String COL_APPT_ID = "appointment_id";

    // Previous Slot Details
    public static final String COL_PREV_SLOT_ID = "prev_slot_id";
    public static final String COL_PREV_STARTS_AT = "prev_starts_at";
    public static final String COL_PREV_ENDS_AT = "prev_ends_at";
    public static final String COL_PREV_DOCTOR_ID = "prev_doctor_id";

    // New Slot Details
    public static final String COL_NEW_SLOT_ID = "new_slot_id";
    public static final String COL_NEW_STARTS_AT = "new_starts_at";
    public static final String COL_NEW_ENDS_AT = "new_ends_at";
    public static final String COL_NEW_DOCTOR_ID = "new_doctor_id";

    // Reschedule Metadata
    public static final String COL_RESCHEDULE_REASON = "reschedule_reason";
    public static final String COL_RESCHEDULED_BY = "rescheduled_by";
    public static final String COL_RESCHEDULED_BY_USER_TYPE = "rescheduled_by_user_type";
    public static final String COL_RESCHEDULED_AT = "rescheduled_at";

    // Data Length Constants
    public static final int RESCHEDULE_REASON_MAX_LENGTH = 500;
}