package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

/**
 * Code Review: COMPLETED
 */
public class ApptConst {

    // Table Name
    public static final String TBL_APPOINTMENT = "appointment";

    // Primary Identifier
    public static final String COL_APPT_ID = "appointment_id";

    // Facility, Branch, Patient, Doctor, Slot, Payment Identifiers
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_SLOT_ID = "doctor_timeslots_id";
    public static final String COL_APPT_PAYMENT_ID = "appointment_payment_id";

    // Code
    public static final String COL_APPT_CODE = "apts_code";

    // Scheduling Details
    public static final String COL_APPT_DATE = "apts_date";
    public static final String COL_APTS_STARTS_AT = "apts_starts_at";
    public static final String COL_APTS_ENDS_AT = "apts_ends_at";
    public static final String COL_STATUS = "apts_status";

    // Meeting
    public static final String COL_MEETING_ID = "apts_meeting_id";

    // Payment Details
    public static final String COL_TOTAL_AMOUNT = "apts_total_amount";
    public static final String COL_IS_FREE_APPOINTMENT = "apts_is_free_appointment";

    // Consultation Details
    public static final String COL_CONSULTATION_MODE = "apts_consultation_mode";
    public static final String COL_CLINICAL_CATEGORY_ID = "apts_clinical_category_id";
    public static final String COL_APPT_TYPE_ID = "apts_appt_type_id";

    // Medical Details
    public static final String COL_REASON = "apts_reason";
    public static final String COL_SYMPTOMS = "apts_symptoms";
    public static final String COL_NOTES = "apts_notes";

    // Records Upload Flag
    public static final String COL_HAS_RECORDS_TO_UPLOAD = "apts_has_records_to_upload";

    // Hold Expiry Tracking
    public static final String COL_HOLD_EXPIRES_AT = "apts_hold_expires_at";

    // Confirmation Tracking
    public static final String COL_CONFIRMED_AT = "apts_confirmed_at";

    // Completion Tracking
    public static final String COL_COMPLETED_AT = "apts_completed_at";
    public static final String COL_COMPLETED_BY_ID = "apts_completed_by_id";

    // Cancellation Tracking
    public static final String COL_CANCELLED_AT = "apts_cancelled_at";
    public static final String COL_CANCELLATION_REASON = "apts_cancellation_reason";
    public static final String COL_CANCELLED_BY_ID = "apts_cancelled_by_id";
    public static final String COL_CANCELLED_BY_USER_TYPE = "apts_cancelled_by_user_type";
    public static final String COL_CANCELLATION_REASON_CODE = "apts_cancellation_reason_code";

    // Data Length Constants
    public static final int APPT_CODE_MAX_LENGTH = 20;
    public static final int REASON_MAX_LENGTH = 500;
    public static final int SYMPTOMS_MAX_LENGTH = 500;
    public static final int CANCELLATION_REASON_MAX_LENGTH = 500;
}