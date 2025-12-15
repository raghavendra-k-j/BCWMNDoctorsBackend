package sentia.aryamba.clinic_mgmt.modules.appointments.constants;

public class ApptConst {

    // Table Name
    public static final String TBL_APPOINTMENT = "appointment";

    // Primary Identifier and Foreign Key Column Names
    public static final String COL_APPT_ID = "appointment_id";
    public static final String COL_FACILITY_ID = "facility_id";
    public static final String COL_BRANCH_ID = "branch_id";
    public static final String COL_PATIENT_ID = "patient_id";
    public static final String COL_DOCTOR_ID = "doctor_id";
    public static final String COL_SLOT_ID = "doctor_timeslots_id";
    public static final String COL_APPT_CODE = "appointment_code";
    public static final String COL_APPT_UID = "apts_uid";


    // Scheduling Details
    public static final String COL_APPT_DATE = "apts_date";
    public static final String COL_APTS_STARTS_AT = "apts_starts_at";
    public static final String COL_APTS_ENDS_AT = "apts_ends_at";
    public static final String COL_STATUS = "apts_status";

    // Consultation Details
    public static final String COL_CONSULTATION_MODE = "apts_consultation_mode";
    public static final String COL_APPT_TYPE_ID = "apts_appt_type_id";
    public static final String COL_CLINICAL_CATEGORY_ID = "apts_clinical_category_id";
    public static final String COL_MEETING_ID = "apts_meeting_id";

    // Payment Details
    public static final String COL_TOTAL_AMOUNT = "apts_total_amount";
    public static final String COL_APTS_PAYMENT_STATUS = "apts_payment_status";
    public static final String COL_APTS_PAYMENT_ID = "apts_payment_id";


    // Medical Details
    public static final String COL_REASON = "apts_reason_for_visit";
    public static final String COL_SYMPTOMS = "apts_symptoms";
    public static final String COL_NOTES = "apts_notes";

    // Hold Expiry Tracking
    public static final String COL_HOLD_EXPIRES_AT = "hold_expires_at";

    // Free Appointment Flag
    public static final String COL_IS_FREE_APPOINTMENT = "is_free_appointment";

    // Cancellation Tracking
    public static final String COL_CANCELLED_AT = "apts_cancelled_at";
    public static final String COL_CANCELLATION_REASON = "apts_cancellation_reason";
    public static final String COL_CANCELLED_BY_PATIENT_ID = "apts_cancelled_by_patient_id";
    public static final String COL_CANCELLED_BY_STAFF_ID = "apts_cancelled_by_staff_id";

    // Data Length Constants
    public static final int APPT_CODE_MAX_LEN = 20;
    public static final int APPT_UID_MAX_LEN = 32;
    public static final int CONSULTATION_TYPE_MAX_LENGTH = 50;
    public static final int REASON_MAX_LENGTH = 500;
    public static final int SYMPTOMS_MAX_LENGTH = 500;
    public static final int CANCELLATION_REASON_MAX_LENGTH = 500;
}